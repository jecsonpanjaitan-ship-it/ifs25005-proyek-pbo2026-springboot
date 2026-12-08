package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.usecase.UlosAdviceUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Generate AI: prompt, ProgressBar, preview, lalu Terapkan. */
public class AdviceDialog extends Dialog {

    private List<UlosSuggestion> current = List.of();
    private AdviceRequest currentRequest;

    public AdviceDialog(UlosAdviceUseCase useCase, int userId, Runnable onApplied) {
        setHeaderTitle("Penasihat Ulos (AI)");
        setWidth("760px");

        TextArea event = new TextArea("Acara");
        event.setPlaceholder("Contoh: Pernikahan adat");
        event.setMaxLength(500);
        TextField role = new TextField("Peran saya");
        role.setPlaceholder("Contoh: orang tua mempelai perempuan");
        DatePicker date = new DatePicker("Tanggal acara (opsional)");
        TextArea note = new TextArea("Catatan tambahan");
        Span notice = new Span("Saran AI bukan pengganti penatua adat. Konfirmasikan sebelum dipakai.");
        notice.getStyle().set("color", "var(--lumo-secondary-text-color)");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Grid<UlosSuggestion> preview = new Grid<>();
        preview.addColumn(UlosSuggestion::ulosType).setHeader("Jenis");
        preview.addColumn(UlosSuggestion::purpose).setHeader("Peruntukan");
        preview.addColumn(s -> s.ownedUlosName() == null ? "Belum dimiliki" : s.ownedUlosName())
                .setHeader("Ulos koleksi");
        preview.addColumn(UlosSuggestion::reason).setHeader("Alasan");
        preview.setAllRowsVisible(true);

        Button generate = new Button("Generate");
        generate.setId("advice-generate");
        generate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button apply = new Button("Terapkan");
        apply.setId("advice-apply");
        apply.setEnabled(false);

        generate.addClickListener(e -> {
            currentRequest = new AdviceRequest(event.getValue(), role.getValue(), date.getValue(), note.getValue());
            AdviceRequest request = currentRequest;
            UI ui = UI.getCurrent();
            progress.setVisible(true);
            generate.setEnabled(false);
            CompletableFuture.supplyAsync(() -> useCase.suggest(request))
                    .whenComplete((result, error) -> ui.access(() -> {
                        progress.setVisible(false);
                        generate.setEnabled(true);
                        if (error != null) {
                            Throwable cause = error.getCause() == null ? error : error.getCause();
                            Ui.error(cause.getMessage());
                            return;
                        }
                        current = result;
                        preview.setItems(result);
                        apply.setEnabled(!result.isEmpty());
                    }));
        });
        apply.addClickListener(e -> {
            try {
                int created = useCase.apply(userId, currentRequest, current).size();
                Ui.success(created + " log RENCANA dibuat");
                close();
                onApplied.run();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });

        VerticalLayout content = new VerticalLayout(event, role, date, note, notice, generate, progress, preview);
        content.setPadding(false);
        add(content);
        getFooter().add(new Button("Tutup", e -> close()), apply);
    }
}
