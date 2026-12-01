package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25007springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private static final long serialVersionUID = 1L;

    private final transient IUserRepository users;

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName("auth-page");

        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setRequired(true);
        ViewSupport.nativeInput(username, "login-username", "username");

        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        password.setRequired(true);
        ViewSupport.nativeInput(password, "login-password", "current-password");

        Span error = new Span();
        error.addClassName("form-error");
        error.getElement().setAttribute("role", "alert");
        error.setVisible(false);

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses login");

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.setWidthFull();
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(event -> {
            error.setVisible(false);
            submit.setEnabled(false);
            String u = username.getValue();
            String p = password.getValue();
            AsyncUi.run(this, () -> auth.login(u, p), user -> {
                AuthSession.login(user);
                UI.getCurrent().navigate("");
            }, failure -> {
                submit.setEnabled(true);
                error.setText(failure.getMessage());
                error.setVisible(true);
            }, progress);
        });

        H1 title = new H1("Masuk ke Cashflow");
        Paragraph subtitle = new Paragraph("Catat pemasukan dan pengeluaran dengan mudah.");
        RouterLink register = new RouterLink("Belum punya akun? Daftar di sini", RegisterView.class);

        Div card = new Div(title, subtitle, username, password, error, progress, submit, register);
        card.addClassName("auth-card");
        ViewSupport.markMain(card);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo(FinanceView.class);
        }
    }
}
