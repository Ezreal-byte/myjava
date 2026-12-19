package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

/**
 * Interactive horizontal SplitPane with a draggable divider handle.
 */
public final class SplitPane extends UiNode {
    private static final float HANDLE_W = 8f;
    private final UiNode left;
    private final UiNode right;
    private float ratio;
    private boolean dragging = false;

    public SplitPane(UiNode left, UiNode right, float initialRatio) {
        this.left = left;
        this.right = right;
        this.ratio = Math.clamp(initialRatio, 0.15f, 0.85f);
        layout.width = Length.FILL;
        layout.height = Length.px(200f);
        addChildInternal(left);
        addChildInternal(right);
    }

    public float ratio() { return ratio; }
    @Override public SplitPane id(String testId) { super.id(testId); return this; }
    @Override public SplitPane height(float px) { super.height(px); return this; }

    @Override public CursorType cursor() { return CursorType.RESIZE_H; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 480f);
        float h = layout.resolveHeight(constraints.maxHeight(), 200f);
        float avail = Math.max(0f, w - HANDLE_W);
        float lw = avail * ratio;
        left.measure(LayoutConstraints.tight(lw, h), ctx);
        right.measure(LayoutConstraints.tight(avail - lw, h), ctx);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        float avail = Math.max(0f, bounds.width() - HANDLE_W);
        float lw = avail * ratio;
        left.arrange(new Rect(bounds.x(), bounds.y(), lw, bounds.height()), ctx);
        right.arrange(new Rect(bounds.x() + lw + HANDLE_W, bounds.y(), Math.max(0f, avail - lw), bounds.height()), ctx);
    }

    private Rect handleRect() {
        float avail = Math.max(0f, bounds().width() - HANDLE_W);
        return new Rect(bounds().x() + avail * ratio, bounds().y(), HANDLE_W, bounds().height());
    }

    @Override
    public UiNode hitTest(float x, float y) {
        if (!isVisible() || !bounds().contains(x, y)) return null;
        if (handleRect().expand(2f).contains(x, y)) return this;
        UiNode lh = left.hitTest(x, y);
        if (lh != null) return lh;
        UiNode rh = right.hitTest(x, y);
        return rh != null ? rh : this;
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect hr = handleRect();
        canvas.fillRect(new Rect(hr.centerX() - 0.5f, hr.y() + 4f, 1f, Math.max(1f, hr.height() - 8f)),
                dragging || ctx.isHovered(this) ? t.primary() : t.border());
        canvas.fillRoundedRect(new Rect(hr.centerX() - 2f, hr.centerY() - 16f, 4f, 32f),
                CornerRadius.all(2f), dragging || ctx.isHovered(this) ? t.primary() : t.borderStrong());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT && handleRect().expand(3f).contains(m.x(), m.y()) -> {
                dragging = true;
                return true;
            }
            case InputEvent.MouseMove m when dragging -> {
                float avail = Math.max(1f, bounds().width() - HANDLE_W);
                ratio = Math.clamp((m.x() - bounds().x()) / avail, 0.20f, 0.80f);
                return true;
            }
            case InputEvent.MouseUp _ when dragging -> {
                dragging = false;
                return true;
            }
            default -> { return false; }
        }
    }
}
