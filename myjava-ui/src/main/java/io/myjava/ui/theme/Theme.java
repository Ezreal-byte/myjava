package io.myjava.ui.theme;

import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.text.FontSpec;

/**
 * Comprehensive design tokens powering all MyJava UI components (Light & Dark themes).
 */
public record Theme(
        String name,
        boolean isDark,
        Color canvasBg,
        Color surface,
        Color surfaceElevated,
        Color surfaceMuted,
        Color border,
        Color borderStrong,
        Color textPrimary,
        Color textSecondary,
        Color textMuted,
        Color textOnPrimary,
        Color primary,
        Color primaryHover,
        Color primaryActive,
        Color primarySoft,
        Color success,
        Color successSoft,
        Color warning,
        Color warningSoft,
        Color danger,
        Color dangerHover,
        Color dangerSoft,
        Color focusRing,
        Color overlayBackdrop,
        Color selectionBg,
        CornerRadius radiusSm,
        CornerRadius radiusMd,
        CornerRadius radiusLg,
        BoxShadow shadowSm,
        BoxShadow shadowMd,
        BoxShadow shadowLg,
        FontSpec fontBody,
        FontSpec fontSmall,
        FontSpec fontHeading,
        FontSpec fontTitle,
        FontSpec fontMono
) {
    private static final Theme LIGHT = new Theme(
            "Light",
            false,
            Color.hex("#F4F6FB"),
            Color.hex("#FFFFFF"),
            Color.hex("#FFFFFF"),
            Color.hex("#EEF1F8"),
            Color.hex("#E2E8F0"),
            Color.hex("#CBD5E1"),
            Color.hex("#0F172A"),
            Color.hex("#334155"),
            Color.hex("#64748B"),
            Color.hex("#FFFFFF"),
            Color.hex("#4F46E5"),
            Color.hex("#4338CA"),
            Color.hex("#3730A3"),
            Color.hex("#EEF2FF"),
            Color.hex("#10B981"),
            Color.hex("#ECFDF5"),
            Color.hex("#F59E0B"),
            Color.hex("#FFFBEB"),
            Color.hex("#EF4444"),
            Color.hex("#DC2626"),
            Color.hex("#FEF2F2"),
            Color.hex("#6366F180"),
            Color.hex("#0F172A78"),
            Color.hex("#4F46E538"),
            CornerRadius.all(6f),
            CornerRadius.all(10f),
            CornerRadius.all(14f),
            new BoxShadow(0f, 1f, 3f, 0f, Color.hex("#0F172A12")),
            new BoxShadow(0f, 4f, 12f, 0f, Color.hex("#0F172A16")),
            new BoxShadow(0f, 12f, 28f, 0f, Color.hex("#0F172A2E")),
            FontSpec.of(14f, FontSpec.WEIGHT_REGULAR),
            FontSpec.of(12f, FontSpec.WEIGHT_REGULAR),
            FontSpec.of(17f, FontSpec.WEIGHT_SEMIBOLD),
            FontSpec.of(22f, FontSpec.WEIGHT_BOLD),
            FontSpec.mono(13f)
    );

    private static final Theme DARK = new Theme(
            "Dark",
            true,
            Color.hex("#0B1020"),
            Color.hex("#121A2E"),
            Color.hex("#18223A"),
            Color.hex("#1E2943"),
            Color.hex("#263452"),
            Color.hex("#384B73"),
            Color.hex("#F8FAFC"),
            Color.hex("#CBD5E1"),
            Color.hex("#8FA1BF"),
            Color.hex("#FFFFFF"),
            Color.hex("#6366F1"),
            Color.hex("#818CF8"),
            Color.hex("#4F46E5"),
            Color.hex("#312E8166"),
            Color.hex("#34D399"),
            Color.hex("#064E3B66"),
            Color.hex("#FBBF24"),
            Color.hex("#78350F66"),
            Color.hex("#F87171"),
            Color.hex("#EF4444"),
            Color.hex("#7F1D1D66"),
            Color.hex("#818CF899"),
            Color.hex("#020617AA"),
            Color.hex("#6366F155"),
            CornerRadius.all(6f),
            CornerRadius.all(10f),
            CornerRadius.all(14f),
            new BoxShadow(0f, 2f, 6f, 0f, Color.hex("#00000040")),
            new BoxShadow(0f, 6f, 16f, 0f, Color.hex("#00000055")),
            new BoxShadow(0f, 14f, 34f, 0f, Color.hex("#00000080")),
            FontSpec.of(14f, FontSpec.WEIGHT_REGULAR),
            FontSpec.of(12f, FontSpec.WEIGHT_REGULAR),
            FontSpec.of(17f, FontSpec.WEIGHT_SEMIBOLD),
            FontSpec.of(22f, FontSpec.WEIGHT_BOLD),
            FontSpec.mono(13f)
    );

    private static final Theme ROSE = LIGHT.withNameAndCanvas(
            "Rose", Color.hex("#FCFCFA"), Color.hex("#FFFFFF"), Color.hex("#F6F5F3"),
            Color.hex("#E8E6E1"), Color.hex("#D4D1C9")
    ).withAccent(Color.hex("#E11D48"));

    private static final Theme EMERALD = LIGHT.withNameAndCanvas(
            "Emerald", Color.hex("#F3FAF7"), Color.hex("#FFFFFF"), Color.hex("#E6F4EE"),
            Color.hex("#D2E9DF"), Color.hex("#B2D8C8")
    ).withAccent(Color.hex("#059669"));

    private static final Theme OCEAN_DARK = DARK.withNameAndCanvas(
            "Ocean Dark", Color.hex("#07131E"), Color.hex("#0E1D2D"), Color.hex("#162A3F"),
            Color.hex("#1F3B57"), Color.hex("#2F557A")
    ).withAccent(Color.hex("#0EA5E9"));

    private static final Theme HIGH_CONTRAST = new Theme(
            "High Contrast", true,
            Color.hex("#000000"), Color.hex("#0D0D0D"), Color.hex("#171717"), Color.hex("#1F1F1F"),
            Color.hex("#FFFFFF"), Color.hex("#FFFF00"),
            Color.hex("#FFFFFF"), Color.hex("#F1F5F9"), Color.hex("#CBD5E1"), Color.hex("#000000"),
            Color.hex("#FACC15"), Color.hex("#FDE047"), Color.hex("#EAB308"), Color.hex("#422006"),
            Color.hex("#4ADE80"), Color.hex("#052E16"), Color.hex("#FBBF24"), Color.hex("#451A03"),
            Color.hex("#FB7185"), Color.hex("#F43F5E"), Color.hex("#4C0519"),
            Color.hex("#FACC15"), Color.hex("#000000CC"), Color.hex("#FACC1555"),
            CornerRadius.all(6f), CornerRadius.all(10f), CornerRadius.all(14f),
            BoxShadow.NONE, BoxShadow.NONE, BoxShadow.NONE,
            FontSpec.of(14f, FontSpec.WEIGHT_MEDIUM), FontSpec.of(12f, FontSpec.WEIGHT_MEDIUM),
            FontSpec.of(17f, FontSpec.WEIGHT_BOLD), FontSpec.of(22f, FontSpec.WEIGHT_BOLD),
            FontSpec.mono(13f)
    );

    public Theme withAccent(Color accent) {
        Color hover = isDark ? accent.lighten(0.14f) : accent.darken(0.10f);
        Color active = isDark ? accent.darken(0.10f) : accent.darken(0.20f);
        Color soft = isDark ? accent.withAlpha(0.22f) : accent.withAlpha(0.11f);
        Color ring = accent.withAlpha(0.45f);
        Color sel = accent.withAlpha(isDark ? 0.34f : 0.20f);
        return new Theme(
                name, isDark, canvasBg, surface, surfaceElevated, surfaceMuted, border, borderStrong,
                textPrimary, textSecondary, textMuted, textOnPrimary,
                accent, hover, active, soft,
                success, successSoft, warning, warningSoft, danger, dangerHover, dangerSoft,
                ring, overlayBackdrop, sel,
                radiusSm, radiusMd, radiusLg, shadowSm, shadowMd, shadowLg,
                fontBody, fontSmall, fontHeading, fontTitle, fontMono
        );
    }

    private Theme withNameAndCanvas(String newName, Color bg, Color surf, Color muted, Color bdr, Color bdrStrong) {
        return new Theme(
                newName, isDark, bg, surf, surf, muted, bdr, bdrStrong,
                textPrimary, textSecondary, textMuted, textOnPrimary,
                primary, primaryHover, primaryActive, primarySoft,
                success, successSoft, warning, warningSoft, danger, dangerHover, dangerSoft,
                focusRing, overlayBackdrop, selectionBg,
                radiusSm, radiusMd, radiusLg, shadowSm, shadowMd, shadowLg,
                fontBody, fontSmall, fontHeading, fontTitle, fontMono
        );
    }

    public static Theme light()        { return LIGHT; }
    public static Theme rose()         { return ROSE; }
    public static Theme emerald()      { return EMERALD; }
    public static Theme dark()         { return DARK; }
    public static Theme oceanDark()    { return OCEAN_DARK; }
    public static Theme highContrast() { return HIGH_CONTRAST; }
}
