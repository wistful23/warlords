package com.def.warlords.desktop;

import com.def.warlords.gui.event.KeyEvent;

/**
 * @author wistful23
 * @version 1.23
 */
public class SimpleKeyEvent extends KeyEvent {

    public SimpleKeyEvent(java.awt.event.KeyEvent e) {
        super(e.getKeyCode(), e.getKeyChar(), e.getModifiersEx() & MODIFIERS_MASK);
    }
}
