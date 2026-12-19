package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.scene.SceneNode;
import io.myjava.platform.InputEvent;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

/**
 * Vertically scrollable viewport with wheel support, interactive scrollbar thumb,
 * and clipped retained scene graph node.
 */
public final class ScrollView extends UiNode {
    private static final float SCROLLBAR_W = 8f;
    private final UiNode content;
    private float scrollY = 0f;
    private float contentHeight = 0f;
    private boolean draggingThumb = false;
    private float dragStartMouseY = 0f;
    private float dragStartScrollY = 0f;

    public ScrollView(UiNode content) {
        this.content = content;
        layout.width = Length.FILL;
        layout.height = Length.FILL;
        addChildInternal(content);
    }

    public float scrollY() { return scrollY; }

    public void scrollTo(float y) {
        float maxScroll = Math.max(0f, contentHeight - bounds().height());
        this.scrollY = Math.clamp(y, 0f, maxScroll);
    }

    @Override public ScrollView id(String testId) { super.id(testId); return this; }
    @Override public ScrollView flexGrow(float g) { super.flexGrow(g); return this; }
    @Override public ScrollView height(float px) { super.height(px); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float availW = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 400f;
        float availH = Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 300f;
        Size cs = content.measure(LayoutConstraints.loose(Math.max(0f, availW - SCROLLBAR_W - 4f), Float.POSITIVE_INFINITY), ctx);
        this.contentHeight = cs.height();
        return new Size(
                constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), availW)),
                constraints.clampHeight(layout.resolveHeight(constraints.maxHeight(), Math.min(availH, cs.height())))
        );
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        float innerW = Math.max(0f, bounds.width() - SCROLLBAR_W - 4f);
        Size cs = content.measure(LayoutConstraints.loose(innerW, Float.POSITIVE_INFINITY), ctx);
        this.contentHeight = cs.height();
        float maxScroll = Math.max(0f, contentHeight - bounds.height());
        scrollY = Math.clamp(scrollY, 0f, maxScroll);
        content.arrange(new Rect(bounds.x(), bounds.y() - scrollY, innerW, Math.max(bounds.height(), cs.height())), ctx);
    }

    @Override
    protected void configureSceneClipAndOffset(SceneNode node) {
        node.setClip(bounds(), CornerRadius.ZERO);
        node.setOffset(0f, 0f);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        // Scrollbar thumb is rendered subtly on the right edge when content overflows
        Rect b = bounds();
        if (contentHeight <= b.height() + 1f) return;
        Theme t = ctx.theme();
        Rect track = new Rect(b.right() - SCROLLBAR_W - 1f, b.y() + 4f, SCROLLBAR_W, Math.max(1f, b.height() - 8f));
        float ratio = b.height() / contentHeight;
        float thumbH = Math.max(28f, track.height() * ratio);
        float maxScroll = Math.max(1f, contentHeight - b.height());
        float thumbY = track.y() + (track.height() - thumbH) * (scrollY / maxScroll);
        Rect thumb = new Rect(track.x(), thumbY, track.width(), thumbH);
        canvas.fillRoundedRect(thumb, CornerRadius.all(SCROLLBAR_W * 0.5f),
                draggingThumb ? t.primary() : t.borderStrong().withAlpha(0.75f));
    }

    @Override
    public UiNode hitTest(float x, float y) {
        if (!isVisible() || !bounds().contains(x, y)) return null;
        if (contentHeight > bounds().height() && x >= bounds().right() - SCROLLBAR_W - 6f) {
            return this;
        }
        UiNode childHit = content.hitTest(x, y);
        return childHit != null ? childHit : this;
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        Rect b = bounds();
        float maxScroll = Math.max(0f, contentHeight - b.height());
        switch (event) {
            case InputEvent.MouseWheel w -> {
                if (maxScroll <= 0f) return false;
                float next = Math.clamp(scrollY + w.deltaY(), 0f, maxScroll);
                if (next != scrollY) {
                    scrollY = next;
                    return true;
                }
                return false;
            }
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT && maxScroll > 0f && m.x() >= b.right() - SCROLLBAR_W - 6f -> {
                draggingThumb = true;
                dragStartMouseY = m.y();
                dragStartScrollY = scrollY;
                return true;
            }
            case InputEvent.MouseMove m when draggingThumb && maxScroll > 0f -> {
                float trackH = Math.max(1f, b.height() - 8f);
                float thumbH = Math.max(28f, trackH * (b.height() / contentHeight));
                float travel = Math.max(1f, trackH - thumbH);
                float dy = m.y() - dragStartMouseY;
                scrollY = Math.clamp(dragStartScrollY + (dy / travel) * maxScroll, 0f, maxScroll);
                return true;
            }
            case InputEvent.MouseUp _ when draggingThumb -> {
                draggingThumb = false;
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.SCROLL_AREA; }
}
