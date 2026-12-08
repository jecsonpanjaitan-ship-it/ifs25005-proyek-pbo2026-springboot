package org.delcom.jeckspringbootulos.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal zoom: klik gambar untuk berpindah antara 1.0x dan 1.8x. */
public class ImagePreviewDialog extends Dialog {

    public ImagePreviewDialog(String path, String title) {
        setHeaderTitle(title);
        Image image = new Image(path, title);
        image.setMaxWidth("100%");
        image.getStyle().set("transition", "transform .2s").set("cursor", "zoom-in");
        boolean[] zoomed = {false};
        image.addClickListener(e -> {
            zoomed[0] = !zoomed[0];
            image.getStyle().set("transform", zoomed[0] ? "scale(1.8)" : "scale(1.0)");
        });
        Div box = new Div(image);
        box.getStyle().set("overflow", "auto").set("max-height", "70vh");
        add(box);
        getFooter().add(new Button("Tutup", e -> close()));
        setWidth("640px");
    }
}
