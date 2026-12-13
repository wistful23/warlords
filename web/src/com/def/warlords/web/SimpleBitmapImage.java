package com.def.warlords.web;

import com.def.warlords.graphics.BitmapImage;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.canvas.ImageData;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLImageElement;
import org.teavm.jso.typedarrays.Uint8ClampedArray;

public class SimpleBitmapImage implements BitmapImage {

    private final HTMLCanvasElement canvas;
    private final ImageData imageData;

    private boolean dirty;

    public SimpleBitmapImage(int width, int height) {
        this.canvas = createCanvas(width, height);
        this.imageData = new ImageData(width, height);
        this.dirty = true;
    }

    public SimpleBitmapImage(HTMLImageElement image) {
        final int width = image.getWidth();
        final int height = image.getHeight();
        this.canvas = createCanvas(width, height);
        final CanvasRenderingContext2D context = (CanvasRenderingContext2D) canvas.getContext("2d");
        context.drawImage(image, 0, 0);
        this.imageData = context.getImageData(0, 0, width, height);
        this.dirty = false;
    }

    @Override
    public int getWidth() {
        return imageData.getWidth();
    }

    @Override
    public int getHeight() {
        return imageData.getHeight();
    }

    @Override
    public int getRGB(int x, int y) {
        final Uint8ClampedArray data = imageData.getData();
        final int p = (y * imageData.getWidth() + x) << 2;
        final int r = data.get(p) & 0xff;
        final int g = data.get(p + 1) & 0xff;
        final int b = data.get(p + 2) & 0xff;
        final int a = data.get(p + 3) & 0xff;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public void setRGB(int x, int y, int rgb) {
        final Uint8ClampedArray data = imageData.getData();
        final int p = (y * imageData.getWidth() + x) << 2;
        data.set(p, (rgb >> 16) & 0xff);
        data.set(p + 1, (rgb >> 8) & 0xff);
        data.set(p + 2, rgb & 0xff);
        data.set(p + 3, (rgb >>> 24) & 0xff);
        dirty = true;
    }

    HTMLCanvasElement getCanvas() {
        if (dirty) {
            final CanvasRenderingContext2D context = (CanvasRenderingContext2D) canvas.getContext("2d");
            context.putImageData(imageData, 0, 0);
            dirty = false;
        }
        return canvas;
    }

    private static HTMLCanvasElement createCanvas(int width, int height) {
        final HTMLCanvasElement element =
                (HTMLCanvasElement) HTMLDocument.current().createElement("canvas");
        element.setWidth(width);
        element.setHeight(height);
        return element;
    }
}
