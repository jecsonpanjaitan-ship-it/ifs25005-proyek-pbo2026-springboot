package org.delcom.jeckspringbootulos.framework.view;

import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import org.delcom.jeckspringbootulos.framework.auth.AuthSession;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | UlosLoka")
public class ProfileView extends VerticalLayout {

    private volatile String uploadName;
    private volatile byte[] uploadBytes;

    public ProfileView(AuthUseCase auth, IFileStorage storage) {
        User user = AuthSession.require();
        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(user.fullName());
        PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diganti)");
        Upload photo = new Upload(UploadHandler.inMemory((metadata, data) -> {
            uploadName = metadata.fileName();
            uploadBytes = data;
        }));
        photo.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        photo.setMaxFiles(1);

        Button save = new Button("Simpan", e -> {
            try {
                String photoPath = uploadBytes == null ? null : storage.store(uploadName, uploadBytes);
                User updated = auth.updateProfile(user.id(), fullName.getValue(), password.getValue(), photoPath);
                AuthSession.login(updated);
                password.clear();
                Ui.success("Profil diperbarui");
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.setId("profile-save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new H2("Profil"));
        if (user.photoPath() != null) {
            Image avatar = new Image(user.photoPath(), "Foto profil");
            avatar.setWidth("96px");
            avatar.setHeight("96px");
            avatar.getStyle().set("border-radius", "50%").set("object-fit", "cover");
            add(avatar);
        }
        add(fullName, password, photo, save);
        setMaxWidth("480px");
    }
}
