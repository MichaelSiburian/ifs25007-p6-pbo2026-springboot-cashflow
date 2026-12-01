package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25007springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25007springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Khusus admin: transaksi satu pengguna (read-only) lewat ?userId=. */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends AuthenticatedView {

    private static final long serialVersionUID = 1L;

    private final transient FinanceUseCase finance;
    private final transient UserUseCase userUseCase;
    private final transient FinancePresenter presenter;
    private final transient FileStorage storage;

    public UserTransactionsView(IUserRepository users, FinanceUseCase finance, UserUseCase userUseCase,
            FinancePresenter presenter, FileStorage storage) {
        super(users);
        this.finance = finance;
        this.userUseCase = userUseCase;
        this.presenter = presenter;
        this.storage = storage;
    }

    @Override
    protected boolean adminOnly() {
        return true;
    }

    @Override
    protected void build(BeforeEnterEvent event) {
        try {
            int targetId = Integer.parseInt(event.getLocation().getQueryParameters().getSingleParameter("userId")
                    .orElse(""));
            User target = userUseCase.getUser(targetId);
            H1 title = new H1("Transaksi " + target.fullName());
            title.addClassName("page-title");
            Paragraph hint = new Paragraph("Username: " + target.username() + " · tampilan hanya baca");
            hint.addClassName("page-hint");
            Button back = new Button("Kembali ke daftar pengguna", VaadinIcon.ARROW_LEFT.create(),
                    e -> getUI().ifPresent(ui -> ui.navigate("users")));
            PageSupport.SummaryCards cards = new PageSupport.SummaryCards();
            cards.update(finance.getSummary(targetId), presenter);
            var grid = PageSupport.transactionGrid(presenter, null,
                    url -> PageSupport.imagePreview(url).open(), storage::urlFor);
            grid.setItems(finance.listTransactions(targetId, "", TransactionTypeFilter.ALL,
                    SortOption.NEWEST_FIRST));
            add(back, title, hint, cards, grid);
            setFlexGrow(1, grid);
        } catch (Exception e) {
            ViewSupport.error("Pengguna tidak ditemukan atau parameter userId tidak valid");
            event.forwardTo(UsersView.class);
        }
    }
}
