package com.def.warlords.gui.event;

/**
 * @author wistful23
 * @version 1.23
 */
public abstract class InputEvent {

    public static final int SHIFT_DOWN_MASK = 1 << 6;
    public static final int CTRL_DOWN_MASK  = 1 << 7;
    public static final int ALT_DOWN_MASK   = 1 << 9;
    public static final int MODIFIERS_MASK  = SHIFT_DOWN_MASK | CTRL_DOWN_MASK | ALT_DOWN_MASK;

    private final int modifiers;

    protected InputEvent(int modifiers) {
        this.modifiers = modifiers;
    }

    public int getModifiers() {
        return modifiers;
    }

    public boolean isShiftDown() {
        return (modifiers & SHIFT_DOWN_MASK) != 0;
    }

    public boolean isControlDown() {
        return (modifiers & CTRL_DOWN_MASK) != 0;
    }

    public boolean isAltDown() {
        return (modifiers & ALT_DOWN_MASK) != 0;
    }
}
