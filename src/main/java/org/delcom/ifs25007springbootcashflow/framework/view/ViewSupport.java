package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Helper kecil bersama untuk semua view. */
final class ViewSupport {

    private ViewSupport() {
    }

    static void success(String message) {
        show(message, NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        show(message, NotificationVariant.LUMO_ERROR);
    }

    static void error(Throwable throwable) {
        error(throwable instanceof DomainException
                ? throwable.getMessage()
                : "Terjadi kesalahan: " + throwable.getMessage());
    }

    private static void show(String message, NotificationVariant variant) {
        Notification notification = Notification.show(message, 4500, Notification.Position.TOP_END);
        notification.addThemeVariants(variant);
    }

    /** Tandai komponen sebagai landmark utama halaman (aksesibilitas). */
    static void markMain(Component component) {
        component.getElement().setAttribute("role", "main");
    }

    /** Pasang id dan autocomplete pada elemen input native (untuk selector uji otomatis & aksesibilitas). */
    static void nativeInput(Component field, String id, String autocomplete) {
        field.addAttachListener(event -> field.getElement().executeJs(
                "const apply = () => { const input = this.inputElement || this.querySelector('input');"
                        + " if (input) { input.id = $0; input.setAttribute('autocomplete', $1); }"
                        + " else { setTimeout(apply, 50); } }; apply();",
                id, autocomplete));
    }
}
