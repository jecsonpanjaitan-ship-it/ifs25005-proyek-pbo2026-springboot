package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | UlosLoka")
public class LoginView extends VerticalLayout {

    public LoginView(AuthUseCase auth) {
        setSizeFull();
        Ui.markMain(this);
        addClassName("login-page");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        Ui.nativeInput(username, "login-username");
        Ui.nativeInput(password, "login-password");
        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("");
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });

        Image logo = new Image("/images/logo-gorga.svg", "Logo UlosLoka");
        logo.addClassName("logo-login");

        VerticalLayout card = new VerticalLayout(logo, new H1("UlosLoka"),
                new Paragraph("Katalog koleksi ulos dan penasihat pemilihan ulos adat."),
                username, password, submit, new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        card.setWidth("360px");
        card.addClassName("login-card");
        add(card);
    }
}