package com.def.warlords.web;

import com.def.warlords.gui.event.MouseEvent;

public class SimpleMouseEvent extends MouseEvent {

    public SimpleMouseEvent(int x, int y, org.teavm.jso.dom.events.MouseEvent e) {
        super(x, y, e.getDetail(), getButton(e), getModifiers(e));
    }

    public SimpleMouseEvent(SimpleMouseEvent e, int modifiers) {
        super(e.getX(), e.getY(), e.getClickCount(), e.getButton(), modifiers);
    }

    private static int getButton(org.teavm.jso.dom.events.MouseEvent e) {
        return switch (e.getButton()) {
            case org.teavm.jso.dom.events.MouseEvent.LEFT_BUTTON -> BUTTON_LEFT;
            case org.teavm.jso.dom.events.MouseEvent.RIGHT_BUTTON -> BUTTON_RIGHT;
            default -> BUTTON_UNSPECIFIED;
        };
    }

    private static int getModifiers(org.teavm.jso.dom.events.MouseEvent e) {
        int modifiers = 0;
        if (e.getShiftKey()) {
            modifiers |= SHIFT_DOWN_MASK;
        }
        if (e.getCtrlKey()) {
            modifiers |= CTRL_DOWN_MASK;
        }
        if (e.getAltKey()) {
            modifiers |= ALT_DOWN_MASK;
        }
        return modifiers;
    }
}
