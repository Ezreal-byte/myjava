package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

/**
 * Tactile keyboard keycap badge (e.g. {@code Kbd("Ctrl")}, {@code Kbd("K")}).
 */
public final class Kbd extends UiNode {
    private final String keyText;

    public Kbd(String keyText) {
        this.keyText = keyText == null ? "" : keyText;
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        FontSpec f = ctx.theme().fontMono().withSize(11.5f).withWeight(FontSpec.WEIGHT_SEMIBOLD);
        ShapedText st = ctx.textShaper().shape(keyText, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        return new Size(constraints.clampWidth(Math.max(24f, st.width() + 14f)), constraints.clampHeight(24f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = CornerRadius.all(5f);
        // Subtle tactile bottom keycap bevel
        canvas.fillRoundedRect(new Rect(b.x(), b.y() + 1.5f, b.width(), b.height() - 1f), r, t.borderStrong());
        Rect face = new Rect(b.x(), b.y(), b.width(), b.height() - 2f);
        canvas.fillRoundedRect(face, r, t.surface());
        canvas.strokeRoundedRect(face, r, new Stroke(t.border(), 1f));

        FontSpec f = t.fontMono().withSize(11.5f).withWeight(FontSpec.WEIGHT_SEMIBOLD);
        ShapedText st = ctx.textShaper().shape(keyText, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        canvas.drawText(st, face.x() + (face.width() - st.width()) * 0.5f,
                face.y() + (face.height() - st.height()) * 0.5f, t.textSecondary());
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT; }
    @Override public String a11yName() { return keyText; }
}
