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

@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {

    private static final long serialVersionUID = 1L;

    private final transient IUserRepository users;

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName("auth-page");

        TextField fullName = new TextField("Nama lengkap");
        fullName.setWidthFull();
        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setRequired(true);
        username.setHelperText("Minimal 3 karakter: huruf, angka, titik, strip, garis bawah");
        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        password.setRequired(true);
        PasswordField confirm = new PasswordField("Ulangi password");
        confirm.setWidthFull();
        confirm.setRequired(true);
        ViewSupport.nativeInput(fullName, "register-fullname", "name");
        ViewSupport.nativeInput(username, "register-username", "username");
        ViewSupport.nativeInput(password, "register-password", "new-password");
        ViewSupport.nativeInput(confirm, "register-confirm", "new-password");

        Span error = new Span();
        error.addClassName("form-error");
        error.getElement().setAttribute("role", "alert");
        error.setVisible(false);

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses pendaftaran");

        Button submit = new Button("Daftar");
        submit.setId("register-submit");
        submit.setWidthFull();
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(event -> {
            error.setVisible(false);
            if (!password.getValue().equals(confirm.getValue())) {
                error.setText("Konfirmasi password tidak sama");
                error.setVisible(true);
                return;
            }
            submit.setEnabled(false);
            String name = fullName.getValue();
            String u = username.getValue();
            String p = password.getValue();
            AsyncUi.run(this, () -> auth.register(u, p, name), user -> {
                AuthSession.login(user);
                ViewSupport.success("Akun berhasil dibuat. Selamat datang, " + user.fullName() + "!");
                UI.getCurrent().navigate("");
            }, failure -> {
                submit.setEnabled(true);
                error.setText(failure.getMessage());
                error.setVisible(true);
            }, progress);
        });

        H1 title = new H1("Daftar Akun Cashflow");
        Paragraph subtitle = new Paragraph("Buat akun untuk mulai mencatat keuangan Anda.");
        RouterLink login = new RouterLink("Sudah punya akun? Masuk", LoginView.class);
        Div card = new Div(title, subtitle, fullName, username, password, confirm, error, progress, submit, login);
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
