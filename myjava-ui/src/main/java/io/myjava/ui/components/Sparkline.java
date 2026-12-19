package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Stroke;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.List;

/**
 * Compact inline vector polyline Sparkline chart.
 */
public final class Sparkline extends UiNode {
    private final List<Float> points;

    public Sparkline(List<Float> points) {
        this.points = List.copyOf(points);
        width(140f);
        height(36f);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(
                constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), 140f)),
                constraints.clampHeight(layout.resolveHeight(constraints.maxHeight(), 36f))
        );
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (points.size() < 2) return;
        Theme t = ctx.theme();
        Rect b = bounds();
        float min = Float.POSITIVE_INFINITY, max = Float.NEGATIVE_INFINITY;
        for (float v : points) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        float range = Math.max(0.001f, max - min);
        float stepX = b.width() / (points.size() - 1);
        Stroke st = new Stroke(t.primary(), 2f);

        float prevX = b.x();
        float prevY = b.bottom() - 4f - ((points.getFirst() - min) / range) * (b.height() - 8f);
        for (int i = 1; i < points.size(); i++) {
            float x = b.x() + i * stepX;
            float y = b.bottom() - 4f - ((points.get(i) - min) / range) * (b.height() - 8f);
            canvas.drawLine(prevX, prevY, x, y, st);
            prevX = x;
            prevY = y;
        }
        canvas.fillCircle(prevX, prevY, 3.5f, t.primary());
    }
}
