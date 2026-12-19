package io.myjava.ui.theme;

import io.myjava.gfx.paint.Color;
import io.myjava.ui.state.Signal;

/**
 * Reactive multi-theme manager supporting built-in presets, light/dark toggle, and live accent overrides.
 */
public final class ThemeManager {
    private final Signal<ThemePreset> preset;
    private final Signal<Color> customAccent = Signal.of(null);
    private final Signal<Theme> activeTheme;

    public ThemeManager(ThemePreset initial) {
        this.preset = Signal.of(initial == null ? ThemePreset.ROSE : initial);
        this.activeTheme = Signal.of(this.preset.peek().theme());
    }

    public Signal<ThemePreset> presetSignal() { return preset; }
    public Signal<Theme> themeSignal() { return activeTheme; }

    public Theme current() {
        return activeTheme.get();
    }

    public ThemePreset currentPreset() {
        return preset.get();
    }

    public void setPreset(ThemePreset next) {
        if (next == null) return;
        preset.set(next);
        customAccent.set(null);
        activeTheme.set(next.theme());
    }

    public void setAccent(Color primaryColor) {
        customAccent.set(primaryColor);
        Theme base = preset.peek().theme();
        activeTheme.set(primaryColor == null ? base : base.withAccent(primaryColor));
    }

    public void toggleDark() {
        Theme cur = activeTheme.peek();
        if (cur.isDark()) {
            setPreset(ThemePreset.ROSE);
        } else {
            setPreset(ThemePreset.DARK);
        }
    }

    public void cyclePreset() {
        ThemePreset[] all = ThemePreset.values();
        int idx = preset.peek().ordinal();
        setPreset(all[(idx + 1) % all.length]);
    }
}
