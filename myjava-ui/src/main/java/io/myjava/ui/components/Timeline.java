package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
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
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

import java.util.List;

public final class Timeline extends UiNode {
    public record Item(String title, String detail, String time, Badge.Variant tone) {}

    private static final float ITEM_H = 54f;
    private final List<Item> items;

    public Timeline(List<Item> items) {
        this.items = List.copyOf(items);
        layout.width = Length.FILL;
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 320f;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(items.size() * ITEM_H));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        float dotX = b.x() + 12f;

        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            float y = b.y() + i * ITEM_H;
            float dotY = y + 12f;
            Color col = switch (it.tone()) {
                case SUCCESS -> t.success();
                case WARNING -> t.warning();
                case DANGER -> t.danger();
                case PRIMARY -> t.primary();
                default -> t.borderStrong();
            };

            if (i < items.size() - 1) {
                canvas.drawLine(dotX, dotY + 7f, dotX, y + ITEM_H + 5f, new Stroke(t.border(), 1.5f));
            }
            canvas.fillCircle(dotX, dotY, 6f, col.withAlpha(0.18f));
            canvas.fillCircle(dotX, dotY, 3.8f, col);

            ShapedText title = ctx.textShaper().shape(it.title(), t.fontBody().withWeight(FontSpec.WEIGHT_SEMIBOLD),
                    Math.max(1f, b.width() - 110f), TextAlign.LEFT);
            canvas.drawText(title, b.x() + 30f, y + 2f, t.textPrimary());

            ShapedText time = ctx.textShaper().shape(it.time(), t.fontSmall(), 80f, TextAlign.RIGHT);
            canvas.drawText(time, b.right() - time.width(), y + 4f, t.textMuted());

            ShapedText detail = ctx.textShaper().shape(it.detail(), t.fontSmall(), Math.max(1f, b.width() - 34f), TextAlign.LEFT);
            canvas.drawText(detail, b.x() + 30f, y + 24f, t.textSecondary());
        }
    }
}
