package org.delcom.jeckspringbootulos.framework.auth;

import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.User;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import java.util.Optional;

/** Menyimpan user yang login di VaadinSession (bertahan setelah refresh halaman). */
public final class AuthSession {

    private AuthSession() {
    }

    public static Optional<User> current() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? Optional.empty() : Optional.ofNullable(session.getAttribute(User.class));
    }

    public static User require() {
        return current().orElseThrow(() -> new IllegalStateException("Belum login"));
    }

    public static boolean isAdmin() {
        return current().map(u -> u.role() == Role.ADMIN).orElse(false);
    }

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(User.class, user);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(User.class, null);
        UI.getCurrent().getPage().setLocation("/login");
        session.getSession().invalidate();
    }
}
