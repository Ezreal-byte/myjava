package io.myjava.ui.input;

import io.myjava.platform.KeyCode;
import io.myjava.platform.KeyModifiers;

import java.util.Locale;

/**
 * Keyboard shortcut descriptor (e.g. {@code KeyStroke.parse("Ctrl+Shift+D")}).
 */
public record KeyStroke(KeyCode key, boolean ctrl, boolean shift, boolean alt) {
    public static KeyStroke of(KeyCode key) {
        return new KeyStroke(key, false, false, false);
    }

    public static KeyStroke parse(String spec) {
        boolean ctrl = false, shift = false, alt = false;
        KeyCode key = KeyCode.UNKNOWN;
        for (String part : spec.split("\\+")) {
            String p = part.trim().toUpperCase(Locale.ROOT);
            switch (p) {
                case "CTRL", "CONTROL" -> ctrl = true;
                case "SHIFT" -> shift = true;
                case "ALT" -> alt = true;
                case "ESC", "ESCAPE" -> key = KeyCode.ESCAPE;
                case "ENTER", "RETURN" -> key = KeyCode.ENTER;
                case "TAB" -> key = KeyCode.TAB;
                case "SPACE" -> key = KeyCode.SPACE;
                case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" ->
                        key = KeyCode.valueOf("DIGIT_" + p);
                default -> key = KeyCode.valueOf(p);
            }
        }
        return new KeyStroke(key, ctrl, shift, alt);
    }

    public boolean matches(KeyCode code, KeyModifiers mods) {
        return this.key == code
                && this.ctrl == mods.ctrl()
                && this.shift == mods.shift()
                && this.alt == mods.alt();
    }

    public String displayLabel() {
        StringBuilder sb = new StringBuilder();
        if (ctrl) sb.append("Ctrl+");
        if (shift) sb.append("Shift+");
        if (alt) sb.append("Alt+");
        String name = key.name();
        if (name.startsWith("DIGIT_")) name = name.substring(6);
        sb.append(name);
        return sb.toString();
    }
}
