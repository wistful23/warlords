package com.def.warlords.desktop;

import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.Color;
import com.def.warlords.graphics.Graphics;

/**
 * @author wistful23
 * @version 1.23
 */
public class SimpleGraphics implements Graphics {

    private final java.awt.Graphics g;

    private Color color;

    public SimpleGraphics(java.awt.Graphics g) {
        this.g = g;
    }

    @Override
    public Color getColor() {
        if (color == null) {
            color = new Color(g.getColor().getRGB());
        }
        return color;
    }

    @Override
    public void setColor(Color color) {
        this.color = color;
        g.setColor(new java.awt.Color(color.getRGB()));
    }

    @Override
    public void fillRect(int x, int y, int width, int height) {
        g.fillRect(x, y, width, height);
    }

    @Override
    public void drawRect(int x, int y, int width, int height) {
        g.drawRect(x, y, width, height);
    }

    @Override
    public void drawImage(BitmapImage image,
                          int dx1, int dy1, int dx2, int dy2,
                          int sx1, int sy1, int sx2, int sy2) {
        if (image == null) {
            return;
        }
        g.drawImage(((SimpleBitmapImage) image).getImage(),
                dx1, dy1, dx2, dy2,
                sx1, sy1, sx2, sy2, null);
    }
}
