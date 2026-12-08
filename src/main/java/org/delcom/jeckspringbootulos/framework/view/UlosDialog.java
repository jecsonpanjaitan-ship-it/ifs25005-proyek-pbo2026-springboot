package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.usecase.UlosInput;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosType;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Dialog tambah/ubah ulos. */
public class UlosDialog extends Dialog {

    private volatile String uploadName;
    private volatile byte[] uploadBytes;

    public UlosDialog(Ulos existing, UlosUseCase useCase, IFileStorage storage, Runnable onSaved) {
        setHeaderTitle(existing == null ? "Tambah Ulos" : "Ubah Ulos");
        setWidth("560px");

        TextField name = new TextField("Nama ulos");
        Select<String> type = new Select<>();
        type.setLabel("Jenis");
        type.setItems(UlosType.ALL);
        TextField use = new TextField("Fungsi adat");
        TextField origin = new TextField("Asal daerah");
        TextField color = new TextField("Warna dominan");
        IntegerField quantity = new IntegerField("Jumlah (lembar)");
        quantity.setMin(0);
        quantity.setStepButtonsVisible(true);
        quantity.setValue(1);
        Select<UlosCondition> condition = new Select<>();
        condition.setLabel("Kondisi");
        condition.setItems(UlosCondition.values());
        condition.setValue(UlosCondition.BAIK);
        IntegerField year = new IntegerField("Tahun perolehan");

        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            uploadName = metadata.fileName();
            uploadBytes = data;
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setDropLabel(new com.vaadin.flow.component.html.Span("Unggah gambar ulos"));

        if (existing != null) {
            name.setValue(existing.name());
            type.setValue(existing.type());
            use.setValue(existing.ceremonialUse());
            origin.setValue(existing.origin() == null ? "" : existing.origin());
            color.setValue(existing.dominantColor() == null ? "" : existing.dominantColor());
            quantity.setValue(existing.quantity());
            condition.setValue(existing.condition());
            year.setValue(existing.acquiredYear());
        }

        FormLayout form = new FormLayout(name, type, use, origin, color, quantity, condition, year, upload);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        add(form);

        Button save = new Button("Simpan", e -> {
            try {
                String image = existing == null ? null : existing.imagePath();
                if (uploadBytes != null) {
                    image = storage.store(uploadName, uploadBytes);
                }
                useCase.save(new UlosInput(existing == null ? null : existing.id(), name.getValue(),
                        type.getValue(), use.getValue(), origin.getValue(), color.getValue(),
                        quantity.getValue(), condition.getValue(), year.getValue(), image));
                Ui.success("Ulos disimpan");
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.setId("ulos-save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Batal", e -> close()), save);
    }
}
