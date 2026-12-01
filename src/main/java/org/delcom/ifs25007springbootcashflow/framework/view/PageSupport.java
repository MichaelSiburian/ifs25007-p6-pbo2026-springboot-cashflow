package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25007springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceSummary;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import java.util.function.Consumer;

/** Komponen UI yang dipakai ulang: kartu ringkasan, tabel transaksi, dialog pratinjau, dialog konfirmasi. */
final class PageSupport {

    private PageSupport() {
    }

    /** Empat kartu ringkasan (total, pemasukan, pengeluaran, saldo). */
    static final class SummaryCards extends HorizontalLayout {

        private static final long serialVersionUID = 1L;
        private final Span count = new Span();
        private final Span income = new Span();
        private final Span expense = new Span();
        private final Span balance = new Span();

        SummaryCards() {
            setWidthFull();
            setSpacing(true);
            addClassName("summary-row");
            add(card("Total transaksi", count, ""), card("Total pemasukan", income, "income"),
                    card("Total pengeluaran", expense, "expense"), card("Saldo", balance, "balance"));
        }

        void update(FinanceSummary summary, FinancePresenter presenter) {
            count.setText(String.valueOf(summary.count()));
            income.setText(presenter.formatMoney(summary.income()));
            expense.setText(presenter.formatMoney(summary.expense()));
            balance.setText(presenter.formatMoney(summary.balance()));
        }

        private static Div card(String label, Span value, String kind) {
            Span title = new Span(label);
            title.addClassName("summary-label");
            value.addClassName("summary-value");
	    if (kind != null && !kind.isBlank()) {
	        value.addClassName(kind.trim());
	    }
            Div card = new Div(title, value);
            card.addClassName("summary-card");
            return card;
        }
    }

    /** Tabel transaksi; tombol hapus dan pratinjau bukti opsional. */
    static Grid<Transaction> transactionGrid(FinancePresenter presenter, Consumer<Transaction> onDelete,
            Consumer<String> onPreview, java.util.function.Function<String, String> urlOf) {
        Grid<Transaction> grid = new Grid<>(Transaction.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.setMinHeight("320px");
        grid.getElement().setAttribute("aria-label", "Daftar transaksi");
        grid.addColumn(Transaction::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Transaction::description).setHeader("Keterangan").setSortable(true).setFlexGrow(3);
        grid.addColumn(t -> presenter.formatMoney(t.amount())).setHeader("Jumlah")
                .setComparator(Transaction::amount).setAutoWidth(true);
        grid.addComponentColumn(t -> typeBadge(t.type())).setHeader("Tipe").setAutoWidth(true);
        grid.addComponentColumn(t -> proofCell(t, onPreview, urlOf)).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatDateTime(t.createdAt())).setHeader("Waktu")
                .setComparator(Transaction::createdAt).setAutoWidth(true);
        if (onDelete != null) {
            grid.addComponentColumn(t -> deleteButton(t, onDelete)).setHeader("Aksi").setAutoWidth(true);
        }
        return grid;
    }

    private static Span typeBadge(TransactionType type) {
        Span badge = new Span(type.label());
        badge.addClassNames("type-badge", type == TransactionType.INCOME ? "income" : "expense");
        return badge;
    }

    private static Component proofCell(Transaction t, Consumer<String> onPreview,
            java.util.function.Function<String, String> urlOf) {
        if (t.proofPath() == null) {
            return new Span("-");
        }
        String url = urlOf.apply(t.proofPath());
        Image thumb = new Image(url, "Bukti transaksi " + t.description());
        thumb.addClassName("proof-thumb");
        Button open = new Button(thumb, event -> onPreview.accept(url));
        open.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        open.getElement().setAttribute("aria-label", "Lihat bukti transaksi " + t.description());
        return open;
    }

    private static Button deleteButton(Transaction t, Consumer<Transaction> onDelete) {
        Button delete = new Button("Hapus", VaadinIcon.TRASH.create(), event -> onDelete.accept(t));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        delete.getElement().setAttribute("aria-label", "Hapus transaksi " + t.description());
        return delete;
    }

    /** Dialog standar: header biru, footer abu-abu dengan tombol rata kanan. */
    static Dialog dialog(String title, String width) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(title);
        dialog.setWidth(width);
        dialog.setMaxWidth("96vw");
        dialog.setCloseOnOutsideClick(false);
        dialog.addClassName("cf-dialog");
        return dialog;
    }

    static Dialog confirm(String title, String message, String confirmLabel, Runnable onConfirm) {
        Dialog dialog = dialog(title, "420px");
        dialog.add(new Span(message));
        Button cancel = new Button("Batal", event -> dialog.close());
        Button ok = new Button(confirmLabel, event -> {
            dialog.close();
            onConfirm.run();
        });
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        dialog.getFooter().add(cancel, ok);
        return dialog;
    }

    /** Pratinjau gambar dengan zoom. */
    static Dialog imagePreview(String url) {
        Dialog dialog = dialog("Pratinjau Bukti", "720px");
        Image image = new Image(url, "Bukti transaksi");
        image.addClassName("preview-image");
        double[] zoom = {1.0};
        Runnable apply = () -> image.getStyle().set("width", Math.round(zoom[0] * 100) + "%");
        apply.run();
        image.addClickListener(event -> {
            zoom[0] = zoom[0] > 1.0 ? 1.0 : 2.0;
            apply.run();
        });
        Div scroller = new Div(image);
        scroller.addClassName("preview-scroll");
        dialog.add(scroller);
        Button smaller = new Button("Perkecil", VaadinIcon.MINUS.create(), event -> {
            zoom[0] = Math.max(0.4, zoom[0] - 0.25);
            apply.run();
        });
        Button bigger = new Button("Perbesar", VaadinIcon.PLUS.create(), event -> {
            zoom[0] = Math.min(4.0, zoom[0] + 0.25);
            apply.run();
        });
        Button close = new Button("Tutup", event -> dialog.close());
        close.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(smaller, bigger, close);
        return dialog;
    }

    static HorizontalLayout toolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.addClassName("toolbar");
        return toolbar;
    }
}
