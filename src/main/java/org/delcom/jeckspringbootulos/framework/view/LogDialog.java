package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.usecase.UlosLogUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import java.time.LocalDate;
import java.util.List;

/** Dialog catat log RENCANA / PAKAI / RAWAT. */
public class LogDialog extends Dialog {

    private volatile String uploadName;
    private volatile byte[] uploadBytes;

    public LogDialog(List<Ulos> collection, int userId, UlosLogUseCase useCase,
                     IFileStorage storage, Runnable onSaved) {
        setHeaderTitle("Catat Log Ulos");
        setWidth("560px");

        Select<Ulos> ulos = new Select<>();
        ulos.setLabel("Ulos");
        ulos.setItems(collection);
        ulos.setItemLabelGenerator(Ulos::name);
        Select<LogType> type = new Select<>();
        type.setLabel("Jenis log");
        type.setItems(LogType.values());
        type.setValue(LogType.PAKAI);
        DatePicker date = new DatePicker("Tanggal");
        date.setValue(LocalDate.now());
        TextField event = new TextField("Nama acara");
        TextArea note = new TextArea("Catatan");
        Upload proof = new Upload(UploadHandler.inMemory((metadata, data) -> {
            uploadName = metadata.fileName();
            uploadBytes = data;
        }));
        proof.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        proof.setMaxFiles(1);
        proof.setDropLabel(new com.vaadin.flow.component.html.Span("Unggah bukti (opsional)"));

        FormLayout form = new FormLayout(ulos, type, date, event, note, proof);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        add(form);

        Button save = new Button("Simpan", e -> {
            try {
                if (ulos.getValue() == null) {
                    Ui.error("Ulos wajib dipilih");
                    return;
                }
                String proofPath = uploadBytes == null ? null : storage.store(uploadName, uploadBytes);
                useCase.record(userId, ulos.getValue().id(), type.getValue(), event.getValue(),
                        date.getValue(), note.getValue(), proofPath);
                Ui.success("Log disimpan");
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.setId("log-save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Batal", e -> close()), save);
    }
}
