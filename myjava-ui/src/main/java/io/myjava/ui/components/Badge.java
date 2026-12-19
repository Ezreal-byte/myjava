package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.function.Supplier;

public final class Badge extends UiNode {
    public enum Variant { NEUTRAL, PRIMARY, SUCCESS, WARNING, DANGER }

    private final Supplier<String> labelSupplier;
    private Variant variant = Variant.NEUTRAL;
    private String lastLabel = "";

    public Badge(String text) {
        this(() -> text);
    }

    public Badge(Supplier<String> labelSupplier) {
        this.labelSupplier = labelSupplier;
    }

    public Badge variant(Variant v) { this.variant = v; return this; }
    public Badge primary() { return variant(Variant.PRIMARY); }
    public Badge success() { return variant(Variant.SUCCESS); }
    public Badge warning() { return variant(Variant.WARNING); }
    public Badge danger()  { return variant(Variant.DANGER); }
    @Override public Badge id(String testId) { super.id(testId); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        lastLabel = labelSupplier.get();
        if (lastLabel == null) lastLabel = "";
        FontSpec font = ctx.theme().fontSmall().withWeight(FontSpec.WEIGHT_SEMIBOLD);
        ShapedText st = ctx.textShaper().shape(lastLabel, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        return new Size(
                constraints.clampWidth(st.width() + 20f),
                constraints.clampHeight(Math.max(24f, st.height() + 8f))
        );
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        lastLabel = labelSupplier.get();
        if (lastLabel == null) lastLabel = "";

        Color bg = switch (variant) {
            case NEUTRAL -> t.surfaceMuted();
            case PRIMARY -> t.primarySoft();
            case SUCCESS -> t.successSoft();
            case WARNING -> t.warningSoft();
            case DANGER -> t.dangerSoft();
        };
        Color fg = switch (variant) {
            case NEUTRAL -> t.textSecondary();
            case PRIMARY -> t.primary();
            case SUCCESS -> t.success();
            case WARNING -> t.warning();
            case DANGER -> t.danger();
        };

        Rect b = bounds();
        CornerRadius pill = CornerRadius.all(b.height() * 0.5f);
        canvas.fillRoundedRect(b, pill, bg);
        canvas.strokeRoundedRect(b, pill, new Stroke(fg.withAlpha(0.28f), 1f));

        FontSpec font = t.fontSmall().withWeight(FontSpec.WEIGHT_SEMIBOLD);
        ShapedText st = ctx.textShaper().shape(lastLabel, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float tx = b.x() + (b.width() - st.width()) * 0.5f;
        float ty = b.y() + (b.height() - st.height()) * 0.5f;
        canvas.drawText(st, tx, ty, fg);
    }

    @Override public A11yRole a11yRole() { return A11yRole.BADGE; }
    @Override public String a11yName() { return lastLabel; }
}
