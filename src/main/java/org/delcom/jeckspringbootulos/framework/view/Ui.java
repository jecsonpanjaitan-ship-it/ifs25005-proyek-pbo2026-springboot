package org.delcom.jeckspringbootulos.framework.view;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import java.time.format.DateTimeFormatter;

/** Helper kecil untuk notifikasi dan elemen uji. */
final class Ui {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private Ui() {
    }

    static void success(String message) {
        Notification n = Notification.show(message, 3000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        Notification n = Notification.show(message, 4000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /** Menandai komponen sebagai landmark utama halaman (role="main") untuk aksesibilitas. */
    static void markMain(HasElement component) {
        component.getElement().setAttribute("role", "main");
    }

    /** Memasang <input slot="input"> native agar mudah dipilih lewat ID di test. */
    static void nativeInput(TextField field, String id) {
        field.getElement().appendChild(slotInput(id));
    }

    static void nativeInput(PasswordField field, String id) {
        field.getElement().appendChild(slotInput(id));
    }

    private static com.vaadin.flow.dom.Element slotInput(String id) {
        Input input = new Input();
        input.setId(id);
        input.getElement().setAttribute("slot", "input");
        return input.getElement();
    }
}