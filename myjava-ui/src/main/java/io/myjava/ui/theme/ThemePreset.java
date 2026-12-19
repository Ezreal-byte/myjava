package io.myjava.ui.theme;

public enum ThemePreset {
    LIGHT("ui.theme.light", Theme.light()),
    ROSE("ui.theme.rose", Theme.rose()),
    EMERALD("ui.theme.emerald", Theme.emerald()),
    DARK("ui.theme.dark", Theme.dark()),
    OCEAN_DARK("ui.theme.ocean", Theme.oceanDark()),
    HIGH_CONTRAST("ui.theme.highContrast", Theme.highContrast());

    private final String i18nKey;
    private final Theme theme;

    ThemePreset(String i18nKey, Theme theme) {
        this.i18nKey = i18nKey;
        this.theme = theme;
    }

    public String i18nKey() { return i18nKey; }
    public Theme theme() { return theme; }
}
