package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        Image logo = new Image("/images/logo-gorga.svg", "Logo UlosLoka");
        logo.addClassName("logo");

        Span title = new Span("UlosLoka");
        title.addClassName("brand");

        HorizontalLayout nav = new HorizontalLayout(
                new RouterLink("Koleksi", DashboardView.class),
                new RouterLink("Profil", ProfileView.class));
        nav.setAlignItems(FlexComponent.Alignment.CENTER);
        nav.getElement().setAttribute("role", "navigation");
        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        if (AuthSession.isAdmin()) {
            nav.add(new RouterLink("Pengguna", UsersView.class),
                    new RouterLink("Log Pengguna", UserLogsView.class));
        }

        Span who = new Span(AuthSession.current().map(User::fullName).orElse(""));
        Button logout = new Button("Keluar", e -> AuthSession.logout());
        logout.setId("logout");
        logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout bar = new HorizontalLayout(logo, title, nav, who, logout);
        bar.addClassName("topbar");
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.expand(nav);
        Header header = new Header(bar);
        header.getStyle().set("width", "100%");
        addToNavbar(header);
    }
}