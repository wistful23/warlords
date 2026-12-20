package com.def.warlords.web;

import com.def.warlords.gui.event.KeyEvent;
import org.teavm.jso.dom.events.KeyboardEvent;

public class SimpleKeyEvent extends KeyEvent {

    public SimpleKeyEvent(KeyboardEvent e) {
        super(getKeyCode(e), getKeyChar(e), getModifiers(e));
    }

    static int getModifiers(KeyboardEvent e) {
        int modifiers = 0;
        if (e.isShiftKey()) {
            modifiers |= SHIFT_DOWN_MASK;
        }
        if (e.isCtrlKey()) {
            modifiers |= CTRL_DOWN_MASK;
        }
        if (e.isAltKey()) {
            modifiers |= ALT_DOWN_MASK;
        }
        return modifiers;
    }

    private static int getKeyCode(KeyboardEvent e) {
        final String code = e.getCode();
        if (code == null) {
            return VK_UNDEFINED;
        }
        if (code.length() == 4 && code.startsWith("Key")) {
            final char ch = code.charAt(3);
            if (ch >= 'A' && ch <= 'Z') {
                return VK_A + (ch - 'A');
            }
        }
        if (code.length() == 6 && code.startsWith("Digit")) {
            final char ch = code.charAt(5);
            if (ch >= '0' && ch <= '9') {
                return VK_0 + (ch - '0');
            }
        }
        if (code.length() == 7 && code.startsWith("Numpad")) {
            final char ch = code.charAt(6);
            if (ch >= '0' && ch <= '9') {
                return VK_NUMPAD0 + (ch - '0');
            }
        }
        return switch (code) {
            case "Backspace" -> VK_BACK_SPACE;
            case "Enter", "NumpadEnter" -> VK_ENTER;
            case "Escape" -> VK_ESCAPE;
            case "Space" -> VK_SPACE;
            case "ArrowLeft" -> VK_LEFT;
            case "ArrowUp" -> VK_UP;
            case "ArrowRight" -> VK_RIGHT;
            case "ArrowDown" -> VK_DOWN;
            case "Slash" -> VK_SLASH;
            case "Delete" -> VK_DELETE;
            case "F1" -> VK_F1;
            case "F2" -> VK_F2;
            case "F3" -> VK_F3;
            case "F4" -> VK_F4;
            case "F5" -> VK_F5;
            case "F6" -> VK_F6;
            case "F7" -> VK_F7;
            case "F8" -> VK_F8;
            case "F9" -> VK_F9;
            case "F10" -> VK_F10;
            case "F11" -> VK_F11;
            case "F12" -> VK_F12;
            default -> VK_UNDEFINED;
        };
    }

    private static char getKeyChar(KeyboardEvent e) {
        final String key = e.getKey();
        return key != null && key.length() == 1 ? key.charAt(0) : 0;
    }
}
