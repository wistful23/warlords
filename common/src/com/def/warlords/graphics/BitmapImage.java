package com.def.warlords.graphics;

/**
 * @author wistful23
 * @version 1.23
 */
public interface BitmapImage {

    int getWidth();
    int getHeight();

    int getRGB(int x, int y);
    void setRGB(int x, int y, int rgb);
}
