package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

import java.util.function.Supplier;

public final class ProgressBar extends UiNode {
    private final Supplier<Float> valueSupplier; // 0.0f .. 1.0f
    private float barHeight = 10f;
    private String label = "Progress";
    private float lastValue = 0f;

    public ProgressBar(Supplier<Float> valueSupplier) {
        this.valueSupplier = valueSupplier;
        layout.width = Length.FILL;
    }

    public ProgressBar barHeight(float h) { this.barHeight = Math.max(4f, h); return this; }
    public ProgressBar label(String label) { this.label = label; return this; }
    @Override public ProgressBar id(String testId) { super.id(testId); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 200f;
        return new Size(
                constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), w)),
                constraints.clampHeight(barHeight)
        );
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Float v = valueSupplier.get();
        lastValue = Math.clamp(v == null ? 0f : v, 0f, 1f);

        Rect b = bounds();
        CornerRadius r = CornerRadius.all(b.height() * 0.5f);
        canvas.fillRoundedRect(b, r, t.surfaceMuted());
        float fillW = b.width() * lastValue;
        if (fillW > 1f) {
            Rect fill = new Rect(b.x(), b.y(), fillW, b.height());
            canvas.fillRoundedRectGradient(fill, r, LinearGradient.horizontal(t.primary(), t.primaryHover().lighten(0.18f)));
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.PROGRESS_BAR; }
    @Override public String a11yName() { return label; }
    @Override public String a11yValue() { return Math.round(lastValue * 100) + "%"; }
}
