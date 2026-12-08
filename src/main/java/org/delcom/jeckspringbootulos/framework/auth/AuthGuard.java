package org.delcom.jeckspringbootulos.framework.auth;

import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.framework.view.DashboardView;
import org.delcom.jeckspringbootulos.framework.view.LoginView;
import org.delcom.jeckspringbootulos.framework.view.RegisterView;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Proteksi rute: anonim ke /login, USER ditolak dari halaman @AdminOnly, user login dijauhkan dari /login. */
@Component
public class AuthGuard implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(
                uiEvent -> uiEvent.getUI().addBeforeEnterListener(this::guard));
    }

    private void guard(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        Optional<User> user = AuthSession.current();
        boolean publicPage = target == LoginView.class || target == RegisterView.class;
        if (publicPage) {
            if (user.isPresent()) {
                event.forwardTo(DashboardView.class);
            }
        } else if (user.isEmpty()) {
            event.forwardTo(LoginView.class);
        } else if (target.isAnnotationPresent(AdminOnly.class) && !AuthSession.isAdmin()) {
            event.forwardTo(DashboardView.class);
        }
    }
}
