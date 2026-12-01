package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/** Layout utama: navbar (brand + menu akun) dan drawer navigasi. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private static final long serialVersionUID = 1L;

    private final transient IUserRepository users;
    private final transient FileStorage storage;
    private final SideNav nav = new SideNav();
    private final Div accountSlot = new Div();

    public MainLayout(IUserRepository users, FileStorage storage) {
        this.users = users;
        this.storage = storage;
        setPrimarySection(Section.DRAWER);

        DrawerToggle toggle = new DrawerToggle();
        toggle.getElement().setAttribute("aria-label", "Buka atau tutup menu navigasi");
        Span brand = new Span("Cashflow");
        brand.addClassName("brand");
        accountSlot.addClassName("account-slot");
        addToNavbar(toggle, brand, accountSlot);

        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        addToDrawer(nav);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var current = AuthSession.currentUser(users);
        if (current.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        render(current.get());
    }

    private void render(User user) {
        nav.removeAll();
        nav.addItem(new SideNavItem("Transaksi", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Laporan", ReportView.class, VaadinIcon.CHART.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }

        Avatar avatar = new Avatar(user.fullName());
        avatar.getElement().setAttribute("aria-hidden", "true");
        if (user.photoPath() != null) {
            avatar.setImage(storage.urlFor(user.photoPath()));
        }
        Span name = new Span(user.fullName());
        name.addClassName("account-name");
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var root = menu.addItem(new HorizontalLayout(avatar, name));
        root.getElement().setAttribute("aria-label", "Menu akun " + user.fullName());
        root.getSubMenu().addItem("Profil", event -> UI.getCurrent().navigate("profile"));
        root.getSubMenu().addItem("Keluar", event -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("login");
        });
        accountSlot.removeAll();
        accountSlot.add(menu);
    }
}
