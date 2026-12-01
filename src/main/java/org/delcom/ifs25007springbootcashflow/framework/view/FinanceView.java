package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25007springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25007springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Catatan Keuangan | Cashflow")
public class FinanceView extends AuthenticatedView {

    private static final long serialVersionUID = 1L;

    private final transient FinanceUseCase finance;
    private final transient FinanceAiUseCase ai;
    private final transient FinancePresenter presenter;
    private final transient FileStorage storage;

    private final PageSupport.SummaryCards cards = new PageSupport.SummaryCards();
    private Grid<Transaction> grid;
    private TextField search;
    private Select<TransactionTypeFilter> typeFilter;
    private Select<SortOption> sort;

    public FinanceView(IUserRepository users, FinanceUseCase finance, FinanceAiUseCase ai,
            FinancePresenter presenter, FileStorage storage) {
        super(users);
        this.finance = finance;
        this.ai = ai;
        this.presenter = presenter;
        this.storage = storage;
    }

    @Override
    protected void build(BeforeEnterEvent event) {
        H1 title = new H1("Catatan Keuangan");
        title.addClassName("page-title");
        Paragraph hint = new Paragraph("Kelola pemasukan dan pengeluaran, lalu pantau saldo Anda.");
        hint.addClassName("page-hint");

        search = new TextField("Cari keterangan");
        search.setPlaceholder("Ketik kata kunci");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        typeFilter = new Select<>();
        typeFilter.setLabel("Tipe transaksi");
        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.setEmptySelectionAllowed(false);
        typeFilter.addValueChangeListener(e -> refresh());

        sort = new Select<>();
        sort.setLabel("Urutkan");
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.setEmptySelectionAllowed(false);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button aiButton = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAiDialog());
        aiButton.addClassName("btn-ai");
        Button income = new Button("Tambah Pemasukan", VaadinIcon.PLUS_CIRCLE.create(),
                e -> openAddDialog(TransactionType.INCOME));
        income.addClassName("btn-income");
        Button expense = new Button("Tambah Pengeluaran", VaadinIcon.MINUS_CIRCLE.create(),
                e -> openAddDialog(TransactionType.EXPENSE));
        expense.addClassName("btn-expense");

        var toolbar = PageSupport.toolbar();
        toolbar.add(search, typeFilter, sort, reload, aiButton, income, expense);

        grid = PageSupport.transactionGrid(presenter, this::confirmDelete, this::preview, storage::urlFor);

        add(title, hint, cards, toolbar, grid);
        setFlexGrow(1, grid);
        refresh();
    }

    private void refresh() {
        grid.setItems(finance.listTransactions(user.id(), search.getValue(), typeFilter.getValue(), sort.getValue()));
        cards.update(finance.getSummary(user.id()), presenter);
    }

    private void preview(String url) {
        PageSupport.imagePreview(url).open();
    }

    private void confirmDelete(Transaction transaction) {
        PageSupport.confirm("Hapus transaksi?", "Transaksi \"" + transaction.description()
                + "\" akan dihapus permanen.", "Hapus", () -> {
                    try {
                        finance.deleteTransaction(user.id(), transaction.id());
                        ViewSupport.success(presenter.deletedMessage(transaction));
                        refresh();
                    } catch (Exception e) {
                        ViewSupport.error(e);
                    }
                }).open();
    }

    private void openAddDialog(TransactionType type) {
        Dialog dialog = PageSupport.dialog(
                type == TransactionType.INCOME ? "Tambah Pemasukan" : "Tambah Pengeluaran", "480px");
        TextField description = new TextField("Keterangan");
        description.setWidthFull();
        description.setRequired(true);
        description.setMaxLength(500);
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setWidthFull();
        amount.setRequired(true);
        amount.setAllowedCharPattern("[0-9]");
        amount.setHelperText("Angka bulat tanpa titik atau koma");
        ImageUpload upload = new ImageUpload("Pilih bukti (opsional)");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan transaksi");
        VerticalLayout body = new VerticalLayout(description, amount, upload, progress);
        body.setPadding(false);
        dialog.add(body);

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            String text = description.getValue();
            String amountText = amount.getValue();
            byte[] data = upload.data();
            String fileName = upload.fileName();
            save.setEnabled(false);
            AsyncUi.run(this, () -> {
                String proof = data == null ? null : storage.store(fileName, new ByteArrayInputStream(data));
                return finance.addTransaction(user.id(), text, amountText, type, proof);
            }, saved -> {
                dialog.close();
                refresh();
                ViewSupport.success(presenter.addedMessage(saved));
            }, failure -> {
                save.setEnabled(true);
                ViewSupport.error(failure);
            }, progress);
        });
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void openAiDialog() {
        Dialog dialog = PageSupport.dialog("Generate Transaksi dengan AI", "640px");
        TextArea prompt = new TextArea("Catatan keuangan");
        prompt.setWidthFull();
        prompt.setMinHeight("120px");
        prompt.setPlaceholder("Contoh: Gajian 5 juta, beli makan siang 25 ribu");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses dengan AI");

        List<AiGeneratedTransaction> generated = new ArrayList<>();
        Grid<AiGeneratedTransaction> preview = new Grid<>(AiGeneratedTransaction.class, false);
        preview.setAllRowsVisible(true);
        preview.getElement().setAttribute("aria-label", "Pratinjau hasil AI");
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(3);
        preview.addColumn(t -> presenter.formatMoney(t.amount())).setHeader("Jumlah").setAutoWidth(true);
        preview.addColumn(t -> t.type().label()).setHeader("Tipe").setAutoWidth(true);

        Button process = new Button("Proses AI", VaadinIcon.MAGIC.create());
        Button saveAll = new Button("Simpan Semua");
        saveAll.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveAll.setEnabled(false);
        Button cancel = new Button("Tutup", e -> dialog.close());

        process.addClickListener(e -> {
            String text = prompt.getValue();
            process.setEnabled(false);
            AsyncUi.run(this, () -> ai.generateTransactions(text), items -> {
                process.setEnabled(true);
                generated.clear();
                generated.addAll(items);
                preview.setItems(generated);
                saveAll.setEnabled(!generated.isEmpty());
                if (generated.isEmpty()) {
                    ViewSupport.error("AI tidak menemukan transaksi pada catatan Anda");
                }
            }, failure -> {
                process.setEnabled(true);
                ViewSupport.error(failure);
            }, progress);
        });
        saveAll.addClickListener(e -> {
            saveAll.setEnabled(false);
            List<AiGeneratedTransaction> items = new ArrayList<>(generated);
            AsyncUi.run(this, () -> ai.saveGeneratedTransactions(user.id(), items), saved -> {
                dialog.close();
                refresh();
                ViewSupport.success(presenter.savedCountMessage(saved.size()));
            }, failure -> {
                saveAll.setEnabled(true);
                ViewSupport.error(failure);
            }, progress);
        });

        VerticalLayout body = new VerticalLayout(prompt, process, progress, preview);
        body.setPadding(false);
        dialog.add(body);
        dialog.getFooter().add(cancel, saveAll);
        dialog.open();
    }
}
