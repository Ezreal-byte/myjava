package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;

public final class Divider extends UiNode {
    private final boolean vertical;

    public Divider(boolean vertical) {
        this.vertical = vertical;
        if (vertical) {
            layout.width = Length.px(1f);
            layout.height = Length.FILL;
        } else {
            layout.width = Length.FILL;
            layout.height = Length.px(1f);
        }
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = vertical ? 1f : (Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 100f);
        float h = vertical ? (Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 20f) : 1f;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        canvas.fillRect(bounds(), ctx.theme().border());
    }

    @Override
    public A11yRole a11yRole() {
        return A11yRole.SEPARATOR;
    }
}
