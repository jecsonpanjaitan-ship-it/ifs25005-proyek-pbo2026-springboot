package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.adapter.presenter.SummaryPresenter;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSort;
import org.delcom.jeckspringbootulos.domain.entity.UlosType;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import org.delcom.jeckspringbootulos.usecase.UlosAdviceUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosLogUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Koleksi | UlosLoka")
public class DashboardView extends VerticalLayout {

    private static final String DELETE_LABEL = "Hapus";

    /** Baris tabel log beserta nama ulos-nya. */
    private record LogRow(UlosLog log, String ulosName) {
    }

    private final UlosUseCase ulosUseCase;
    private final UlosLogUseCase logUseCase;
    private final SummaryPresenter presenter;
    private final User user;

    private final FlexLayout cards = new FlexLayout();
    private final TextField search = new TextField();
    private final Select<String> typeFilter = new Select<>();
    private final Select<UlosCondition> conditionFilter = new Select<>();
    private final Select<UlosSort> sort = new Select<>();
    private final Grid<Ulos> grid = new Grid<>();
    private final Grid<LogRow> logGrid = new Grid<>();

    public DashboardView(UlosUseCase ulosUseCase, UlosLogUseCase logUseCase, UlosAdviceUseCase adviceUseCase,
                         IFileStorage storage, SummaryPresenter presenter) {
        this.ulosUseCase = ulosUseCase;
        this.logUseCase = logUseCase;
        this.presenter = presenter;
        this.user = AuthSession.require();
        boolean admin = AuthSession.isAdmin();

        cards.getStyle().set("flex-wrap", "wrap").set("gap", "var(--lumo-space-m)");

        search.setPlaceholder("Cari nama ulos");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        typeFilter.setPlaceholder("Semua jenis");
        typeFilter.setItems(UlosType.ALL);
        typeFilter.setEmptySelectionAllowed(true);
        typeFilter.addValueChangeListener(e -> refresh());
        conditionFilter.setPlaceholder("Semua kondisi");
        conditionFilter.setItems(UlosCondition.values());
        conditionFilter.setEmptySelectionAllowed(true);
        conditionFilter.addValueChangeListener(e -> refresh());
        sort.setItems(UlosSort.values());
        sort.setItemLabelGenerator(s -> s == UlosSort.NEWEST ? "Terbaru" : "Nama A-Z");
        sort.setEmptySelectionAllowed(false);
        sort.setValue(UlosSort.NEWEST);
        sort.addValueChangeListener(e -> refresh());

        Button add = new Button("Tambah Ulos", e -> new UlosDialog(null, ulosUseCase, storage, this::refresh).open());
        add.setId("ulos-add");
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add.setVisible(admin);
        Button record = new Button("Catat Log", e -> new LogDialog(
                ulosUseCase.list(null, null, null, UlosSort.NAME), user.id(), logUseCase, storage, this::refresh).open());
        record.setId("log-add");
        Button ai = new Button("Generate AI", e -> new AdviceDialog(adviceUseCase, user.id(), this::refresh).open());
        ai.setId("advice-open");

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, conditionFilter, sort, add, record, ai);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        configureUlosGrid(storage, admin);
        configureLogGrid();

        add(new H1("Koleksi Ulos"), cards, toolbar, grid, new H2("Log Saya"), logGrid);
        setSizeFull();
        Ui.markMain(this);
        refresh();
    }

    private void configureUlosGrid(IFileStorage storage, boolean admin) {
        grid.addComponentColumn(this::thumbnail).setHeader("Gambar").setAutoWidth(true);
        grid.addColumn(Ulos::name).setHeader("Nama").setAutoWidth(true);
        grid.addColumn(Ulos::type).setHeader("Jenis");
        grid.addColumn(Ulos::ceremonialUse).setHeader("Fungsi adat").setAutoWidth(true);
        grid.addColumn(Ulos::quantity).setHeader("Jumlah");
        grid.addColumn(u -> u.condition().name()).setHeader("Kondisi");
        grid.addColumn(u -> u.updatedAt().format(Ui.DATE_TIME)).setHeader("Diperbarui").setAutoWidth(true);
        if (admin) {
            grid.addComponentColumn(u -> {
                Button edit = new Button("Ubah", e -> new UlosDialog(u, ulosUseCase, storage, this::refresh).open());
                Button delete = new Button(DELETE_LABEL, e -> confirmDelete(DELETE_LABEL + " " + u.name() + " beserta lognya?",
                        () -> ulosUseCase.delete(u.id())));
                delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                return new HorizontalLayout(edit, delete);
            }).setHeader("Aksi").setAutoWidth(true);
        }
        grid.setHeight("360px");
    }

    private void configureLogGrid() {
        logGrid.addColumn(r -> r.log().logDate().format(Ui.DATE)).setHeader("Tanggal");
        logGrid.addColumn(LogRow::ulosName).setHeader("Ulos").setAutoWidth(true);
        logGrid.addColumn(r -> r.log().logType().name()).setHeader("Jenis");
        logGrid.addColumn(r -> r.log().eventName() == null ? "-" : r.log().eventName()).setHeader("Acara").setAutoWidth(true);
        logGrid.addColumn(r -> r.log().note() == null ? "" : r.log().note()).setHeader("Catatan").setAutoWidth(true);
        logGrid.addComponentColumn(r -> {
            Button delete = new Button(DELETE_LABEL, e -> confirmDelete("Hapus log ini?", () -> logUseCase.delete(r.log().id())));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            return delete;
        }).setHeader("Aksi");
        logGrid.setHeight("280px");
    }

    private com.vaadin.flow.component.Component thumbnail(Ulos u) {
        if (u.imagePath() == null) {
            return new Span("-");
        }
        Image image = new Image(u.imagePath(), u.name());
        image.setWidth("48px");
        image.setHeight("48px");
        image.getStyle().set("object-fit", "cover").set("cursor", "zoom-in").set("border-radius", "6px");
        image.addClickListener(e -> new ImagePreviewDialog(u.imagePath(), u.name()).open());
        return image;
    }

    private void confirmDelete(String text, Runnable action) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Konfirmasi hapus");
        dialog.setText(text);
        dialog.setCancelable(true);
        dialog.setConfirmText(DELETE_LABEL);
        dialog.addConfirmListener(e -> {
            try {
                action.run();
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        dialog.open();
    }

    private void refresh() {
        cards.removeAll();
        Map<Integer, String> ulosNames = ulosUseCase.list(null, null, null, UlosSort.NAME).stream()
                .collect(Collectors.toMap(Ulos::id, Ulos::name));
        presenter.cards(ulosUseCase.summary()).forEach(c -> cards.add(card(c)));
        grid.setItems(ulosUseCase.list(search.getValue(), typeFilter.getValue(),
                conditionFilter.getValue(), sort.getValue()));
        logGrid.setItems(logUseCase.listForUser(user.id()).stream()
                .map(l -> new LogRow(l, ulosNames.getOrDefault(l.ulosId(), "-")))
                .toList());
    }

    private Div card(SummaryPresenter.Card c) {
        Span label = new Span(c.label());
        label.addClassName("stat-label");
        Span value = new Span(c.value());
        value.addClassName("stat-value");
        Div box = new Div(label, new Div(value));
        box.addClassName("stat-card");
        return box;
    }
}