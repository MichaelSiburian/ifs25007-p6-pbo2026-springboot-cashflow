package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25007springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25007springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceSummary;
import org.delcom.ifs25007springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Laporan ringkas: ringkasan angka, perbandingan pemasukan vs pengeluaran, dan 5 transaksi terakhir. */
@Route(value = "laporan", layout = MainLayout.class)
@PageTitle("Laporan | Cashflow")
public class ReportView extends AuthenticatedView {

    private static final long serialVersionUID = 1L;

    private final transient FinanceUseCase finance;
    private final transient FinancePresenter presenter;

    public ReportView(IUserRepository users, FinanceUseCase finance, FinancePresenter presenter) {
        super(users);
        this.finance = finance;
        this.presenter = presenter;
    }

    @Override
    protected void build(BeforeEnterEvent event) {
        H1 title = new H1("Laporan Keuangan");
        title.addClassName("page-title");
        FinanceSummary summary = finance.getSummary(user.id());
        PageSupport.SummaryCards cards = new PageSupport.SummaryCards();
        cards.update(summary, presenter);

        long total = summary.income() + summary.expense();
        double incomeShare = total == 0 ? 0 : (summary.income() * 100.0) / total;
        H2 compare = new H2("Pemasukan vs Pengeluaran");
        Div bar = new Div();
        bar.addClassName("share-bar");
        bar.getElement().setAttribute("role", "img");
        bar.getElement().setAttribute("aria-label", "Pemasukan " + Math.round(incomeShare)
                + " persen, pengeluaran " + Math.round(100 - incomeShare) + " persen dari total arus kas");
        Div incomePart = new Div();
        incomePart.addClassName("share-income");
        incomePart.getStyle().set("width", incomeShare + "%");
        Div expensePart = new Div();
        expensePart.addClassName("share-expense");
        expensePart.getStyle().set("width", (total == 0 ? 0 : 100 - incomeShare) + "%");
        bar.add(incomePart, expensePart);
        Paragraph legend = new Paragraph("Hijau: pemasukan · Merah: pengeluaran");
        legend.addClassName("page-hint");

        H2 latest = new H2("5 Transaksi Terbaru");
        var grid = PageSupport.transactionGrid(presenter, null, url -> { }, p -> p);
        grid.setAllRowsVisible(true);
        grid.setItems(finance.listTransactions(user.id(), "", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST)
                .stream().limit(5).toList());

        add(title, cards, compare, bar, legend, latest, grid);
    }
}
