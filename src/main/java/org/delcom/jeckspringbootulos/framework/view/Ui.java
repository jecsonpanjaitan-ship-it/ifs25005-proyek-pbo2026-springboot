package org.delcom.jeckspringbootulos.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import java.time.format.DateTimeFormatter;

/** Helper kecil untuk notifikasi dan elemen uji. */
final class Ui {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private static final String BIND_INPUT_ID_JS = """
            const host = this;
            const apply = () => {
              const input = host.inputElement || host.querySelector('input[slot="input"]');
              if (input) { input.id = $0; return true; }
              return false;
            };
            let attempts = 0;
            const retry = () => {
              if (!apply() && attempts++ < 200) { requestAnimationFrame(retry); }
            };
            retry();
            """;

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

    /** Memberi id pada input bawaan field setelah komponen siap, agar mudah dipilih di test dan grading. */
    static void nativeInput(TextField field, String id) {
        bindInputId(field, id);
    }

    static void nativeInput(PasswordField field, String id) {
        bindInputId(field, id);
    }

    private static void bindInputId(Component field, String id) {
        field.addAttachListener(event -> field.getElement().executeJs(BIND_INPUT_ID_JS, id));
    }
}