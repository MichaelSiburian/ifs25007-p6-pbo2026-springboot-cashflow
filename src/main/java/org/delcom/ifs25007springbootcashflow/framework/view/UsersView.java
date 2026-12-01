package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Khusus admin: daftar pengguna dan akses ke transaksi tiap pengguna (read-only). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends AuthenticatedView {

    private static final long serialVersionUID = 1L;

    private final transient UserUseCase userUseCase;

    public UsersView(IUserRepository users, UserUseCase userUseCase) {
        super(users);
        this.userUseCase = userUseCase;
    }

    @Override
    protected boolean adminOnly() {
        return true;
    }

    @Override
    protected void build(BeforeEnterEvent event) {
        H1 title = new H1("Daftar Pengguna");
        title.addClassName("page-title");
        Paragraph hint = new Paragraph("Lihat transaksi pengguna lain (hanya baca).");
        hint.addClassName("page-hint");

        Grid<User> grid = new Grid<>(User.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.getElement().setAttribute("aria-label", "Daftar pengguna");
        grid.addColumn(User::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::username).setHeader("Username").setSortable(true);
        grid.addColumn(User::fullName).setHeader("Nama lengkap").setSortable(true).setFlexGrow(2);
        grid.addColumn(u -> u.role().name()).setHeader("Peran").setAutoWidth(true);
        grid.addComponentColumn(u -> {
            Button open = new Button("Lihat transaksi", e -> UI.getCurrent().navigate("user-transactions",
                    QueryParameters.simple(Map.of("userId", String.valueOf(u.id())))));
            open.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            open.getElement().setAttribute("aria-label", "Lihat transaksi " + u.username());
            return open;
        }).setHeader("Aksi").setAutoWidth(true);
        grid.setItems(userUseCase.listUsers());

        add(title, hint, grid);
        setFlexGrow(1, grid);
    }
}
