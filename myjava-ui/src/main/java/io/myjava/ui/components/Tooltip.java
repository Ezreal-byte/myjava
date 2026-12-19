package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

/**
 * Hover-activated floating Tooltip wrapping any child {@link UiNode}.
 */
public final class Tooltip extends UiNode {
    private final UiNode child;
    private final String tip;
    private final TipBubble bubble = new TipBubble();

    public Tooltip(String tip, UiNode child) {
        this.tip = tip == null ? "" : tip;
        this.child = child;
        addChildInternal(child);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return child.measure(constraints, ctx);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        child.arrange(bounds, ctx);
        if (isDescendantHovered(ctx.hoveredNode())) {
            Size bs = bubble.measure(LayoutConstraints.loose(280f, 40f), ctx);
            float bx = bounds.centerX() - bs.width() * 0.5f;
            float by = Math.max(4f, bounds.y() - bs.height() - 6f);
            bubble.arrange(new Rect(bx, by, bs.width(), bs.height()), ctx);
            ctx.addOverlay(this, bubble);
        }
    }

    private boolean isDescendantHovered(UiNode hovered) {
        UiNode cur = hovered;
        while (cur != null) {
            if (cur == this || cur == child) return true;
            cur = cur.parent();
        }
        return false;
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {}

    private final class TipBubble extends UiNode {
        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            ShapedText st = ctx.textShaper().shape(tip, ctx.theme().fontSmall(), 260f, TextAlign.LEFT);
            return new Size(st.width() + 18f, Math.max(26f, st.height() + 10f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Rect b = bounds();
            canvas.drawShadow(b, CornerRadius.all(6f), ctx.theme().shadowMd());
            canvas.fillRoundedRect(b, CornerRadius.all(6f), Color.hex("#0F172A"));
            ShapedText st = ctx.textShaper().shape(tip, ctx.theme().fontSmall(), b.width() - 16f, TextAlign.LEFT);
            canvas.drawText(st, b.x() + 9f, b.centerY() - st.height() * 0.5f, Color.WHITE);
        }
    }
}
