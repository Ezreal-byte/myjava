package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

import java.util.List;

/**
 * Hardware-accelerated native vector BarChart.
 */
public final class BarChart extends UiNode {
    public record Datum(String label, float value) {}

    private final List<Datum> data;

    public BarChart(List<Datum> data) {
        this.data = List.copyOf(data);
        layout.width = Length.FILL;
        layout.height = Length.px(160f);
    }

    @Override public BarChart height(float px) { super.height(px); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 320f;
        float h = layout.resolveHeight(constraints.maxHeight(), 160f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (data.isEmpty()) return;
        Theme t = ctx.theme();
        Rect b = bounds();
        float topPad = 20f;
        float botPad = 24f;
        float chartH = Math.max(20f, b.height() - topPad - botPad);
        float maxVal = 1f;
        for (Datum d : data) maxVal = Math.max(maxVal, d.value());

        // Subtle horizontal gridlines
        for (int g = 0; g <= 3; g++) {
            float gy = b.y() + topPad + chartH * (g / 3f);
            canvas.drawLine(b.x(), gy, b.right(), gy, new Stroke(t.border().withAlpha(0.6f), 1f));
        }

        float slotW = b.width() / data.size();
        float barW = Math.min(36f, slotW * 0.55f);

        for (int i = 0; i < data.size(); i++) {
            Datum d = data.get(i);
            float bh = Math.max(3f, chartH * (d.value() / maxVal));
            float bx = b.x() + i * slotW + (slotW - barW) * 0.5f;
            float by = b.y() + topPad + chartH - bh;
            Rect bar = new Rect(bx, by, barW, bh);
            canvas.fillRoundedRectGradient(bar, CornerRadius.top(6f),
                    LinearGradient.vertical(t.primary().lighten(0.14f), t.primary()));

            ShapedText valT = ctx.textShaper().shape(String.format("%.0f", d.value()), t.fontSmall(), slotW, TextAlign.CENTER);
            canvas.drawText(valT, bx + (barW - valT.width()) * 0.5f, by - valT.height() - 2f, t.textMuted());

            ShapedText lblT = ctx.textShaper().shape(d.label(), t.fontSmall(), slotW, TextAlign.CENTER);
            canvas.drawText(lblT, bx + (barW - lblT.width()) * 0.5f, b.y() + topPad + chartH + 5f, t.textSecondary());
        }
    }
}
