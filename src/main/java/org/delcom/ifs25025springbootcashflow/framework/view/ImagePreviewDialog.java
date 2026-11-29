package org.delcom.ifs25025springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

public class ImagePreviewDialog extends Dialog {

    private static final double NORMAL_ZOOM = 1.0;
    private static final double MAX_ZOOM = 1.8;

    private final Image image = new Image();
    private final Div imageContainer = new Div();
    private boolean zoomed;

    public ImagePreviewDialog(String title, String imageUrl) {
        setHeaderTitle(title);
        setWidth("700px");

        image.setSrc(imageUrl);
        image.setWidth("100%");
        image.getStyle().set("transform-origin", "top left");
        image.getStyle().set("transition", "transform 0.25s ease");
        image.addClickListener(event -> toggleZoom());

        imageContainer.getStyle().set("overflow", "auto");
        imageContainer.getStyle().set("max-height", "70vh");
        imageContainer.add(image);

        Button close = new Button("Tutup", event -> close());
        close.getElement().getStyle().set("margin-left", "auto");
        getFooter().add(close);

        applyZoom();
        add(imageContainer);
    }

    public Image getImage() {
        return image;
    }

    public boolean isZoomed() {
        return zoomed;
    }

    public double getZoomLevel() {
        return zoomed ? MAX_ZOOM : NORMAL_ZOOM;
    }

    private void toggleZoom() {
        zoomed = !zoomed;
        applyZoom();
    }

    private void applyZoom() {
        image.getStyle().set("transform", "scale(" + getZoomLevel() + ")");
        image.getStyle().set("cursor", zoomed ? "zoom-out" : "zoom-in");
    }
}