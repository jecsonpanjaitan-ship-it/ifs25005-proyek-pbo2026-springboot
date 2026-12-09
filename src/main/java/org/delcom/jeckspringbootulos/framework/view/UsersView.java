package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.framework.auth.AdminOnly;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | UlosLoka")
@AdminOnly
public class UsersView extends VerticalLayout {

    public UsersView(AuthUseCase auth) {
        Grid<User> grid = new Grid<>();
        grid.addColumn(User::username).setHeader("Username");
        grid.addColumn(User::fullName).setHeader("Nama lengkap").setAutoWidth(true);
        grid.addColumn(u -> u.role().name()).setHeader("Role");
        grid.setItems(auth.listUsers());
        add(new H1("Daftar Pengguna"), grid);
        setSizeFull();
        Ui.markMain(this);
    }
}