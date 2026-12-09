package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSort;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.framework.auth.AdminOnly;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosLogUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import java.util.stream.Collectors;

/** Log milik semua pengguna (read-only). */
@Route(value = "user-logs", layout = MainLayout.class)
@PageTitle("Log Pengguna | UlosLoka")
@AdminOnly
public class UserLogsView extends VerticalLayout {

    public UserLogsView(AuthUseCase auth, UlosLogUseCase logUseCase, UlosUseCase ulosUseCase) {
        Map<Integer, String> users = auth.listUsers().stream()
                .collect(Collectors.toMap(User::id, User::fullName));
        Map<Integer, String> ulos = ulosUseCase.list(null, null, null, UlosSort.NAME).stream()
                .collect(Collectors.toMap(Ulos::id, Ulos::name));

        Select<User> filter = new Select<>();
        filter.setLabel("Pengguna");
        filter.setPlaceholder("Semua pengguna");
        filter.setItems(auth.listUsers());
        filter.setItemLabelGenerator(u -> u == null ? "Semua pengguna" : u.fullName());
        filter.setEmptySelectionAllowed(true);

        Grid<UlosLog> grid = new Grid<>();
        grid.addColumn(l -> l.logDate().format(Ui.DATE)).setHeader("Tanggal");
        grid.addColumn(l -> users.getOrDefault(l.userId(), "-")).setHeader("Pengguna").setAutoWidth(true);
        grid.addColumn(l -> ulos.getOrDefault(l.ulosId(), "-")).setHeader("Ulos").setAutoWidth(true);
        grid.addColumn(l -> l.logType().name()).setHeader("Jenis");
        grid.addColumn(l -> l.eventName() == null ? "-" : l.eventName()).setHeader("Acara").setAutoWidth(true);
        grid.setItems(logUseCase.listAll());
        filter.addValueChangeListener(e -> grid.setItems(e.getValue() == null
                ? logUseCase.listAll()
                : logUseCase.listForUser(e.getValue().id())));

        add(new H1("Log Semua Pengguna"), filter, grid);
        setSizeFull();
        Ui.markMain(this);
    }
}