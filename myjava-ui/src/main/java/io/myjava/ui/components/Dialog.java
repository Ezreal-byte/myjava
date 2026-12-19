package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

/**
 * Modal dialog with translucent backdrop, elevated centered surface, Escape dismissal, and focus trapping.
 */
public final class Dialog extends UiNode {
    private final Signal<Boolean> open;
    private final String title;
    private final FlexBox card;
    private float dialogWidth = 440f;

    public Dialog(Signal<Boolean> open, String title, UiNode body, UiNode... footerActions) {
        this.open = open;
        this.title = title;
        FlexBox footer = new FlexBox(FlexDirection.ROW)
                .justify(io.myjava.ui.layout.JustifyContent.END)
                .gap(10f)
                .children(footerActions);

        this.card = new FlexBox(FlexDirection.COLUMN)
                .padding(24f)
                .gap(16f)
                .radius(14f)
                .background(Theme::surfaceElevated)
                .border(Theme::border, 1f)
                .shadow(Theme::shadowLg)
                .children(
                        new Text(title).heading(),
                        new Divider(false),
                        body,
                        footer
                );
        addChildInternal(this.card);
    }

    public Dialog dialogWidth(float w) { this.dialogWidth = w; return this; }
    @Override public Dialog id(String testId) { super.id(testId); return this; }

    @Override
    public boolean isVisible() {
        return Boolean.TRUE.equals(open.get());
    }

    @Override
    public boolean isModalScope() {
        return isVisible();
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        if (!isVisible()) return Size.ZERO;
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 800f;
        float h = Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 600f;
        card.measure(LayoutConstraints.loose(Math.min(dialogWidth, w - 48f), Math.max(100f, h - 48f)), ctx);
        return new Size(w, h);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        if (!isVisible()) return;
        float maxW = Math.min(dialogWidth, Math.max(220f, bounds.width() - 48f));
        Size cs = card.measure(LayoutConstraints.loose(maxW, Math.max(120f, bounds.height() - 48f)), ctx);
        float cx = bounds.x() + (bounds.width() - maxW) * 0.5f;
        float cy = bounds.y() + (bounds.height() - cs.height()) * 0.5f;
        card.arrange(new Rect(cx, cy, maxW, cs.height()), ctx);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (!isVisible()) return;
        canvas.fillRect(bounds(), ctx.theme().overlayBackdrop());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (!isVisible()) return false;
        switch (event) {
            case InputEvent.KeyDown k when k.key() == KeyCode.ESCAPE -> {
                open.set(false);
                return true;
            }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && !card.bounds().contains(m.x(), m.y()) -> {
                open.set(false);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.DIALOG; }
    @Override public String a11yName() { return title; }
}
