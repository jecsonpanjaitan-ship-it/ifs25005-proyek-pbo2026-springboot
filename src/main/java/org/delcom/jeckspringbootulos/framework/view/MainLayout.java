package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        H3 title = new H3("UlosLoka");
        title.getStyle().set("margin", "0 var(--lumo-space-m)");

        HorizontalLayout nav = new HorizontalLayout(
                new RouterLink("Koleksi", DashboardView.class),
                new RouterLink("Profil", ProfileView.class));
        nav.setAlignItems(FlexComponent.Alignment.CENTER);
        if (AuthSession.isAdmin()) {
            nav.add(new RouterLink("Pengguna", UsersView.class),
                    new RouterLink("Log Pengguna", UserLogsView.class));
        }

        Span who = new Span(AuthSession.current().map(User::fullName).orElse(""));
        Button logout = new Button("Keluar", e -> AuthSession.logout());
        logout.setId("logout");
        logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout bar = new HorizontalLayout(title, nav, who, logout);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.expand(nav);
        addToNavbar(bar);
    }
}
