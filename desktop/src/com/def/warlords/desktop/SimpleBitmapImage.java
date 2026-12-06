package com.def.warlords.desktop;

import com.def.warlords.graphics.BitmapImage;

import java.awt.image.BufferedImage;

/**
 * @author wistful23
 * @version 1.23
 */
public class SimpleBitmapImage implements BitmapImage {

    private final BufferedImage image;

    public SimpleBitmapImage(BufferedImage image) {
        this.image = image;
    }

    public SimpleBitmapImage(int width, int height) {
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    public BufferedImage getImage() {
        return image;
    }

    @Override
    public int getWidth() {
        return image.getWidth();
    }

    @Override
    public int getHeight() {
        return image.getHeight();
    }

    @Override
    public int getRGB(int x, int y) {
        return image.getRGB(x, y);
    }

    @Override
    public void setRGB(int x, int y, int rgb) {
        image.setRGB(x, y, rgb);
    }
}
