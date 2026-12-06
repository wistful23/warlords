package com.def.warlords.gui.event;

/**
 * @author wistful23
 * @version 1.23
 */
public class MouseEvent extends InputEvent {

    public static final int BUTTON_UNSPECIFIED  = 0;
    public static final int BUTTON_LEFT         = 1;
    public static final int BUTTON_RIGHT        = 2;

    private final int x;
    private final int y;
    private final int clickCount;
    private final int button;

    public MouseEvent(int x, int y) {
        this(x, y, 0, BUTTON_UNSPECIFIED, 0);
    }

    public MouseEvent(int x, int y, int clickCount) {
        this(x, y, clickCount, BUTTON_UNSPECIFIED, 0);
    }

    public MouseEvent(int x, int y, int clickCount, int button, int modifiers) {
        super(modifiers);
        this.x = x;
        this.y = y;
        this.clickCount = clickCount;
        this.button = button;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getClickCount() {
        return clickCount;
    }

    public int getButton() {
        return button;
    }
}
