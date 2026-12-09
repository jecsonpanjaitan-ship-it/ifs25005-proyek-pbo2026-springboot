package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Daftar | UlosLoka")
public class RegisterView extends VerticalLayout {

    public RegisterView(AuthUseCase auth) {
        setSizeFull();
        Ui.markMain(this);
        addClassName("login-page");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        TextField fullName = new TextField("Nama lengkap");
        PasswordField password = new PasswordField("Password (minimal 8 karakter)");
        Ui.nativeInput(username, "register-username");
        Ui.nativeInput(fullName, "register-fullname");
        Ui.nativeInput(password, "register-password");
        Button submit = new Button("Daftar");
        submit.setId("register-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickListener(e -> {
            try {
                auth.register(username.getValue(), fullName.getValue(), password.getValue());
                Ui.success("Registrasi berhasil, silakan masuk");
                UI.getCurrent().navigate("login");
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });

        Image logo = new Image("/images/logo-gorga.svg", "Logo UlosLoka");
        logo.addClassName("logo-login");

        VerticalLayout card = new VerticalLayout(logo, new H1("Daftar Akun"), username, fullName, password,
                submit, new RouterLink("Sudah punya akun? Masuk", LoginView.class));
        card.setWidth("360px");
        card.addClassName("login-card");
        add(card);
    }
}