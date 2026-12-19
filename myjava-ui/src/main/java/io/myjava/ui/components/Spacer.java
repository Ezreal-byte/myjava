package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

public final class Spacer extends UiNode {
    public Spacer() {
        layout.flexGrow = 1f;
    }

    public Spacer(float fixedPx) {
        layout.flexGrow = 0f;
        width(fixedPx);
        height(fixedPx);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(
                constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), 0f)),
                constraints.clampHeight(layout.resolveHeight(constraints.maxHeight(), 0f))
        );
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {}
}
