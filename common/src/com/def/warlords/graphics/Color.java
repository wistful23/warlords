package com.def.warlords.graphics;

/**
 * @author wistful23
 * @version 1.23
 */
public final class Color {

    private final int rgb;

    public Color(int rgb) {
        this.rgb = rgb | 0xff000000;
    }

    public int getRGB() {
        return rgb;
    }
}
