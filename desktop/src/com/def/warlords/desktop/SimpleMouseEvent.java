package com.def.warlords.desktop;

import com.def.warlords.gui.event.MouseEvent;

/**
 * @author wistful23
 * @version 1.23
 */
public class SimpleMouseEvent extends MouseEvent {

    public SimpleMouseEvent(java.awt.event.MouseEvent e) {
        super(e.getX(), e.getY(), e.getClickCount(), getButton(e),
                e.getModifiersEx() & MODIFIERS_MASK);
    }

    public SimpleMouseEvent(SimpleMouseEvent e, int awtModifiers) {
        super(e.getX(), e.getY(), e.getClickCount(), e.getButton(),
                awtModifiers & MODIFIERS_MASK);
    }

    private static int getButton(java.awt.event.MouseEvent e) {
        return switch (e.getButton()) {
            case java.awt.event.MouseEvent.BUTTON1 -> BUTTON_LEFT;
            case java.awt.event.MouseEvent.BUTTON3 -> BUTTON_RIGHT;
            default -> BUTTON_UNSPECIFIED;
        };
    }
}
