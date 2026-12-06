package com.def.warlords.graphics;

/**
 * @author wistful23
 * @version 1.23
 */
public interface Graphics {

    Color getColor();
    void setColor(Color color);

    void fillRect(int x, int y, int width, int height);
    void drawRect(int x, int y, int width, int height);

    void drawImage(BitmapImage image,
                   int dx1, int dy1, int dx2, int dy2,
                   int sx1, int sy1, int sx2, int sy2);
}
