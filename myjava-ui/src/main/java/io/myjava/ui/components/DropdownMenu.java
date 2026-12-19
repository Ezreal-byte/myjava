package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.List;

/**
 * Trigger button + floating action DropdownMenu rendered via overlay layer.
 */
public final class DropdownMenu extends UiNode {
    public record MenuItem(String label, String shortcut, boolean danger, Runnable action) {}

    private final Button trigger;
    private final List<MenuItem> items;
    private boolean open = false;
    private final MenuPopup popup = new MenuPopup();

    public DropdownMenu(String triggerLabel, List<MenuItem> items) {
        this.items = List.copyOf(items);
        this.trigger = new Button(triggerLabel + " ▾").secondary().onClick(() -> open = !open);
        addChildInternal(trigger);
    }

    @Override public DropdownMenu id(String testId) { super.id(testId); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return trigger.measure(constraints, ctx);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        trigger.arrange(bounds, ctx);
        if (open) {
            float w = Math.max(200f, bounds.width());
            float h = items.size() * 34f + 12f;
            popup.arrange(new Rect(bounds.x(), bounds.bottom() + 6f, w, h), ctx);
            ctx.addOverlay(this, popup);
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

    private final class MenuPopup extends UiNode {
        private int hoveredIdx = -1;

        @Override public CursorType cursor() { return CursorType.POINTER; }
        @Override public Size measure(LayoutConstraints constraints, UiContext ctx) { return bounds().size(); }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            Rect b = bounds();
            canvas.drawShadow(b, t.radiusMd(), t.shadowLg());
            canvas.fillRoundedRect(b, t.radiusMd(), t.surfaceElevated());
            canvas.strokeRoundedRect(b, t.radiusMd(), new Stroke(t.border(), 1f));

            for (int i = 0; i < items.size(); i++) {
                MenuItem it = items.get(i);
                Rect r = new Rect(b.x() + 6f, b.y() + 6f + i * 34f, b.width() - 12f, 34f);
                if (i == hoveredIdx) {
                    canvas.fillRoundedRect(r, CornerRadius.all(6f), it.danger() ? t.dangerSoft() : t.surfaceMuted());
                }
                ShapedText lt = ctx.textShaper().shape(it.label(), t.fontBody(), r.width() - 60f, TextAlign.LEFT);
                canvas.drawText(lt, r.x() + 10f, r.centerY() - lt.height() * 0.5f, it.danger() ? t.danger() : t.textPrimary());
                if (it.shortcut() != null && !it.shortcut().isEmpty()) {
                    ShapedText st = ctx.textShaper().shape(it.shortcut(), t.fontSmall(), 60f, TextAlign.RIGHT);
                    canvas.drawText(st, r.right() - st.width() - 8f, r.centerY() - st.height() * 0.5f, t.textMuted());
                }
            }
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            Rect b = bounds();
            switch (event) {
                case InputEvent.MouseMove m -> {
                    int idx = (int) Math.floor((m.y() - (b.y() + 6f)) / 34f);
                    int next = (idx >= 0 && idx < items.size()) ? idx : -1;
                    if (next != hoveredIdx) { hoveredIdx = next; ctx.requestFrame(); }
                    return true;
                }
                case InputEvent.MouseUp m when m.button() == MouseButton.LEFT -> {
                    int idx = (int) Math.floor((m.y() - (b.y() + 6f)) / 34f);
                    open = false;
                    if (idx >= 0 && idx < items.size() && items.get(idx).action() != null) {
                        items.get(idx).action().run();
                    }
                    return true;
                }
                default -> { return false; }
            }
        }
    }
}
