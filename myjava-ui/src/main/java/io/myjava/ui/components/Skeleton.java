package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

public final class Skeleton extends UiNode {
    private float radius = 8f;

    public Skeleton(float widthPx, float heightPx) {
        if (widthPx > 0) width(widthPx); else widthFill();
        height(Math.max(8f, heightPx));
    }

    public Skeleton radius(float r) { this.radius = r; return this; }
    public Skeleton circle() { this.radius = 999f; return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 160f);
        float h = layout.resolveHeight(constraints.maxHeight(), 16f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        canvas.fillRoundedRectGradient(bounds(), CornerRadius.all(radius),
                LinearGradient.horizontal(t.surfaceMuted(), t.border().withAlpha(0.65f)));
    }
}
