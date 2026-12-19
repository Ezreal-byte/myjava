package io.myjava.ui.input;

import io.myjava.platform.KeyCode;
import io.myjava.platform.KeyModifiers;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global and scoped keyboard shortcut registry.
 */
public final class Keymap {
    public record Binding(KeyStroke stroke, String description, Runnable action) {}

    private final Map<KeyStroke, Binding> bindings = new LinkedHashMap<>();

    public Keymap bind(String shortcut, String description, Runnable action) {
        return bind(KeyStroke.parse(shortcut), description, action);
    }

    public Keymap bind(KeyStroke stroke, String description, Runnable action) {
        bindings.put(stroke, new Binding(stroke, description, action));
        return this;
    }

    public boolean dispatch(KeyCode key, KeyModifiers modifiers) {
        for (Binding binding : bindings.values()) {
            if (binding.stroke().matches(key, modifiers)) {
                binding.action().run();
                return true;
            }
        }
        return false;
    }

    public Map<KeyStroke, Binding> bindings() {
        return Collections.unmodifiableMap(bindings);
    }
}
