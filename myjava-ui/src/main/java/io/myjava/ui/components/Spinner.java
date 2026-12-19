package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Stroke;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

public final class Spinner extends UiNode {
    private final float size;

    public Spinner(float size) {
        this.size = Math.max(16f, size);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(size), constraints.clampHeight(size));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        float d = Math.min(b.width(), b.height());
        float cx = b.centerX(), cy = b.centerY();
        float sw = Math.max(2.5f, d * 0.13f);
        float r = (d - sw) * 0.5f;
        canvas.strokeCircle(cx, cy, r, new Stroke(t.surfaceMuted(), sw));
        Stroke arc = new Stroke(t.primary(), sw);
        for (int i = 0; i < 10; i++) {
            double a0 = -Math.PI / 2.0 + (2.0 * Math.PI * i / 32.0);
            double a1 = -Math.PI / 2.0 + (2.0 * Math.PI * (i + 1) / 32.0);
            canvas.drawLine((float) (cx + Math.cos(a0) * r), (float) (cy + Math.sin(a0) * r),
                    (float) (cx + Math.cos(a1) * r), (float) (cy + Math.sin(a1) * r), arc);
        }
    }
}
