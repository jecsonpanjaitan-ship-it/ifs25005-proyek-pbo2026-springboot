package org.delcom.jeckspringbootulos.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;

@Route("login")
@PageTitle("Masuk | UlosLoka")
public class LoginView extends VerticalLayout {

    public LoginView(AuthUseCase auth) {
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Input username = field("login-username", "text", "username");
        Input password = field("login-password", "password", "current-password");

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });

        VerticalLayout card = new VerticalLayout(new H2("UlosLoka"),
                new Paragraph("Katalog koleksi ulos dan penasihat pemilihan ulos adat."),
                row("Username", username), row("Password", password), submit,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        card.setWidth("360px");
        card.getStyle().set("box-shadow", "var(--lumo-box-shadow-m)").set("border-radius", "12px");
        add(card);
    }

    /** Input HTML biasa (tanpa shadow DOM) agar selector #id selalu ditemukan. */
    private static Input field(String id, String type, String autocomplete) {
        Input input = new Input();
        input.setId(id);
        input.setType(type);
        input.setValueChangeMode(ValueChangeMode.EAGER);
        input.getElement().setAttribute("autocomplete", autocomplete);
        input.getStyle().set("width", "100%").set("box-sizing", "border-box")
                .set("padding", "var(--lumo-space-s)").set("font", "inherit")
                .set("border", "1px solid var(--lumo-contrast-30pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");
        return input;
    }

    private static Div row(String labelText, Input input) {
        NativeLabel label = new NativeLabel(labelText);
        label.setFor(input.getId().orElse(""));
        label.getStyle().set("display", "block").set("font-weight", "500");
        Div row = new Div(label, input);
        row.setWidthFull();
        return row;
    }
}