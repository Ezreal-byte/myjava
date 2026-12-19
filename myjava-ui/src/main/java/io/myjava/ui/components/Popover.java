package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

/**
 * Trigger button + floating overlay Popover card rendered above sibling containers.
 */
public final class Popover extends UiNode {
    private final Button trigger;
    private final FlexBox popupCard;
    private boolean open = false;
    private float popupWidth = 260f;

    public Popover(String triggerLabel, UiNode content) {
        this.trigger = new Button(triggerLabel).secondary().onClick(() -> open = !open);
        this.popupCard = new FlexBox(FlexDirection.COLUMN)
                .padding(14f)
                .gap(8f)
                .radius(12f)
                .background(Theme::surfaceElevated)
                .border(Theme::border, 1f)
                .shadow(Theme::shadowLg)
                .child(content);
        addChildInternal(trigger);
    }

    public Popover popupWidth(float w) { this.popupWidth = w; return this; }
    @Override public Popover id(String testId) { super.id(testId); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return trigger.measure(constraints, ctx);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        trigger.arrange(bounds, ctx);
        if (open) {
            Size ps = popupCard.measure(LayoutConstraints.loose(popupWidth, 320f), ctx);
            popupCard.arrange(new Rect(bounds.x(), bounds.bottom() + 6f, popupWidth, ps.height()), ctx);
            ctx.addOverlay(this, popupCard);
        }
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {}

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (open && event instanceof InputEvent.KeyDown k && k.key() == KeyCode.ESCAPE) {
            open = false;
            return true;
        }
        return false;
    }
}
