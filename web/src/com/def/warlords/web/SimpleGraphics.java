package com.def.warlords.web;

import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.Color;
import com.def.warlords.graphics.Graphics;
import com.def.warlords.graphics.Palette;
import org.teavm.jso.JSBody;
import org.teavm.jso.canvas.CanvasRenderingContext2D;

public class SimpleGraphics implements Graphics {

    private final CanvasRenderingContext2D context;

    private Color color;

    public SimpleGraphics(CanvasRenderingContext2D context) {
        this.context = context;
        disableImageSmoothing(context);
        setColor(Palette.BLACK);
    }

    @Override
    public Color getColor() {
        return color;
    }

    @Override
    public void setColor(Color color) {
        this.color = color;
        final String style = "#" + Integer.toHexString(0x1000000 | (color.getRGB() & 0xffffff)).substring(1);
        context.setFillStyle(style);
    }

    @Override
    public void fillRect(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        context.fillRect(x, y, width, height);
    }

    @Override
    public void drawRect(int x, int y, int width, int height) {
        if (width < 0 || height < 0) {
            return;
        }
        context.fillRect(x, y, width + 1, 1);
        context.fillRect(x, y + height, width + 1, 1);
        context.fillRect(x, y, 1, height + 1);
        context.fillRect(x + width, y, 1, height + 1);
    }

    @Override
    public void drawImage(BitmapImage image,
                          int dx1, int dy1, int dx2, int dy2,
                          int sx1, int sy1, int sx2, int sy2) {
        if (image == null) {
            return;
        }
        final int sw = sx2 - sx1;
        final int sh = sy2 - sy1;
        final int dw = dx2 - dx1;
        final int dh = dy2 - dy1;
        if (sw <= 0 || sh <= 0 || dw <= 0 || dh <= 0) {
            return;
        }
        context.drawImage(((SimpleBitmapImage) image).getCanvas(), sx1, sy1, sw, sh, dx1, dy1, dw, dh);
    }

    @JSBody(params = "context", script = "context.imageSmoothingEnabled = false;")
    private static native void disableImageSmoothing(CanvasRenderingContext2D context);
}
