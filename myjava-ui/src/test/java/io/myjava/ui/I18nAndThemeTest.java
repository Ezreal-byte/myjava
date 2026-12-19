package io.myjava.ui;

import io.myjava.gfx.paint.Color;
import io.myjava.ui.i18n.I18n;
import io.myjava.ui.theme.Theme;
import io.myjava.ui.theme.ThemeManager;
import io.myjava.ui.theme.ThemePreset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class I18nAndThemeTest {

    @AfterEach
    void restoreLocale() {
        I18n.setLocale(Locale.SIMPLIFIED_CHINESE);
    }

    @Test
    void i18nLoadsUtf8PropertiesAcrossThreeLocales() {
        I18n.setLocale(Locale.SIMPLIFIED_CHINESE);
        assertEquals("确定", I18n.t("ui.ok"));
        assertEquals("取消", I18n.t("ui.cancel"));

        I18n.setLocale(Locale.US);
        assertEquals("OK", I18n.t("ui.ok"));
        assertEquals("Cancel", I18n.t("ui.cancel"));

        I18n.setLocale(Locale.JAPAN);
        assertEquals("確認", I18n.t("ui.ok"));
        assertEquals("キャンセル", I18n.t("ui.cancel"));

        // Missing key falls back gracefully to key itself
        assertEquals("missing.key.xyz", I18n.t("missing.key.xyz"));

        // Cycling locales covers all supported locales
        I18n.setLocale(Locale.SIMPLIFIED_CHINESE);
        I18n.cycleLocale();
        assertEquals(Locale.US, I18n.peekLocale());
        I18n.cycleLocale();
        assertEquals(Locale.JAPAN, I18n.peekLocale());
        I18n.cycleLocale();
        assertEquals(Locale.SIMPLIFIED_CHINESE, I18n.peekLocale());
    }

    @Test
    void themeManagerSupportsAllSixPresetsAndAccentOverride() {
        ThemeManager tm = new ThemeManager(ThemePreset.ROSE);
        assertEquals(ThemePreset.ROSE, tm.currentPreset());
        assertFalse(tm.current().isDark());

        for (ThemePreset preset : ThemePreset.values()) {
            tm.setPreset(preset);
            Theme t = tm.current();
            assertNotNull(t);
            assertNotNull(t.primary());
            assertNotNull(t.surface());
            assertNotNull(t.textPrimary());
        }

        tm.setPreset(ThemePreset.LIGHT);
        tm.toggleDark();
        assertTrue(tm.current().isDark());
        tm.toggleDark();
        assertFalse(tm.current().isDark());

        Color custom = Color.hex("#0D9488");
        tm.setAccent(custom);
        assertEquals(custom, tm.current().primary());
    }
}
