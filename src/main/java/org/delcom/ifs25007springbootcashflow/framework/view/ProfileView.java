package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25007springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.io.ByteArrayInputStream;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends AuthenticatedView {

    private static final long serialVersionUID = 1L;

    private final transient UserUseCase userUseCase;
    private final transient FileStorage storage;

    public ProfileView(IUserRepository users, UserUseCase userUseCase, FileStorage storage) {
        super(users);
        this.userUseCase = userUseCase;
        this.storage = storage;
    }

    @Override
    protected void build(BeforeEnterEvent event) {
        H1 title = new H1("Profil Saya");
        title.addClassName("page-title");
        Paragraph hint = new Paragraph("Username: " + user.username() + " · Peran: " + user.role().name());
        hint.addClassName("page-hint");

        Avatar avatar = new Avatar(user.fullName());
        avatar.setHeight("72px");
        avatar.setWidth("72px");
        avatar.getElement().setAttribute("aria-label", "Foto profil " + user.fullName());
        if (user.photoPath() != null) {
            avatar.setImage(storage.urlFor(user.photoPath()));
        }

        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(user.fullName());
        fullName.setWidthFull();
        PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diganti)");
        password.setWidthFull();
        ImageUpload upload = new ImageUpload("Pilih foto profil");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan profil");

        Button save = new Button("Simpan Perubahan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            String name = fullName.getValue();
            String newPassword = password.getValue();
            byte[] data = upload.data();
            String fileName = upload.fileName();
            save.setEnabled(false);
            AsyncUi.run(this, () -> {
                User updated = userUseCase.updateProfile(user.id(), name, newPassword);
                if (data != null) {
                    updated = userUseCase.updatePhoto(user.id(),
                            storage.store(fileName, new ByteArrayInputStream(data)));
                }
                return updated;
            }, updated -> {
                AuthSession.login(updated);
                ViewSupport.success("Profil berhasil diperbarui");
                UI.getCurrent().getPage().reload();
            }, failure -> {
                save.setEnabled(true);
                ViewSupport.error(failure);
            }, progress);
        });

        Div form = new Div(avatar, fullName, password, upload, progress, save);
        form.addClassName("form-card");
        add(title, hint, form);
    }
}
