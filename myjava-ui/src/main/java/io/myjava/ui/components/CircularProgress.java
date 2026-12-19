package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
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

import java.util.function.Supplier;

/**
 * Circular vector progress ring drawn via smooth arc segments.
 */
public final class CircularProgress extends UiNode {
    private final Supplier<Float> valueSupplier; // 0..1
    private final float diameter;

    public CircularProgress(Supplier<Float> valueSupplier, float diameter) {
        this.valueSupplier = valueSupplier;
        this.diameter = Math.max(32f, diameter);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(diameter), constraints.clampHeight(diameter));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        float d = Math.min(b.width(), b.height());
        float cx = b.centerX();
        float cy = b.centerY();
        float strokeW = Math.max(4f, d * 0.11f);
        float r = (d - strokeW) * 0.5f;

        canvas.strokeCircle(cx, cy, r, new Stroke(t.surfaceMuted(), strokeW));

        float v = Math.clamp(valueSupplier.get() == null ? 0f : valueSupplier.get(), 0f, 1f);
        int segs = Math.max(1, Math.round(v * 36));
        Stroke arc = new Stroke(t.primary(), strokeW);
        for (int i = 0; i < segs; i++) {
            double a0 = -Math.PI / 2.0 + (2.0 * Math.PI * i / 36.0);
            double a1 = -Math.PI / 2.0 + (2.0 * Math.PI * (i + 1) / 36.0);
            canvas.drawLine(
                    (float) (cx + Math.cos(a0) * r), (float) (cy + Math.sin(a0) * r),
                    (float) (cx + Math.cos(a1) * r), (float) (cy + Math.sin(a1) * r), arc);
        }

        String pct = Math.round(v * 100) + "%";
        ShapedText st = ctx.textShaper().shape(pct, t.fontSmall().withWeight(FontSpec.WEIGHT_BOLD), d, TextAlign.CENTER);
        canvas.drawText(st, cx - st.width() * 0.5f, cy - st.height() * 0.5f, t.textPrimary());
    }

    @Override public A11yRole a11yRole() { return A11yRole.PROGRESS_BAR; }
}
