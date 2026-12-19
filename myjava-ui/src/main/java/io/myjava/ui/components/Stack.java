package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

/**
 * Z-ordered overlay container. Every visible child is laid out across the Stack's bounds.
 */
public final class Stack extends UiNode {
    public Stack children(UiNode... nodes) {
        for (UiNode n : nodes) addChildInternal(n);
        return this;
    }

    @Override public Stack id(String testId) { super.id(testId); return this; }
    @Override public Stack widthFill() { super.widthFill(); return this; }
    @Override public Stack heightFill() { super.heightFill(); return this; }
    @Override public Stack flexGrow(float g) { super.flexGrow(g); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = 0f, h = 0f;
        for (UiNode c : children) {
            if (c.isVisible()) {
                Size s = c.measure(constraints, ctx);
                w = Math.max(w, s.width());
                h = Math.max(h, s.height());
            }
        }
        return new Size(
                constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), w)),
                constraints.clampHeight(layout.resolveHeight(constraints.maxHeight(), h))
        );
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        Rect inner = bounds.inset(layout.padding);
        for (UiNode c : children) {
            if (c.isVisible()) {
                c.arrange(inner, ctx);
            }
        }
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        // Children paint in Z-order
    }
}
