package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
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
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Dropdown combobox component rendering its menu via {@link UiContext#addOverlay(UiNode, UiNode)}.
 */
public final class Select<T> extends UiNode {
    private final Signal<T> selected;
    private final List<T> options;
    private String label = "Select";
    private boolean expanded = false;
    private final PopupMenu popup = new PopupMenu();

    public Select(Signal<T> selected, List<T> options) {
        this.selected = selected;
        this.options = List.copyOf(options);
        layout.width = Length.FILL;
    }

    public Select<T> label(String label) { this.label = label; return this; }
    @Override public Select<T> id(String testId) { super.id(testId); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    public boolean isExpanded() { return expanded; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 220f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(38f));
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        if (expanded) {
            float itemH = 34f;
            float popH = options.size() * itemH + 12f;
            Rect popBounds = new Rect(bounds.x(), bounds.bottom() + 6f, bounds.width(), popH);
            popup.arrange(popBounds, ctx);
            ctx.addOverlay(this, popup);
        }
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        boolean hovered = ctx.isHovered(this);
        boolean focused = ctx.focusManager().isFocused(this);

        canvas.fillRoundedRect(b, r, t.surface());
        Color border = (expanded || focused) ? t.primary() : (hovered ? t.borderStrong() : t.border());
        canvas.strokeRoundedRect(b, r, new Stroke(border, (expanded || focused) ? 1.5f : 1f));

        T cur = selected.get();
        String text = cur == null ? "" : String.valueOf(cur);
        ShapedText st = ctx.textShaper().shape(text, t.fontBody(), Math.max(1f, b.width() - 40f), TextAlign.LEFT);
        canvas.drawText(st, b.x() + 12f, b.y() + (b.height() - st.height()) * 0.5f, t.textPrimary());

        // Chevron indicator
        float cx = b.right() - 18f;
        float cy = b.centerY();
        Stroke ch = new Stroke(t.textMuted(), 1.75f);
        if (expanded) {
            canvas.drawLine(cx - 4f, cy + 2f, cx, cy - 2.5f, ch);
            canvas.drawLine(cx, cy - 2.5f, cx + 4f, cy + 2f, ch);
        } else {
            canvas.drawLine(cx - 4f, cy - 2f, cx, cy + 2.5f, ch);
            canvas.drawLine(cx, cy + 2.5f, cx + 4f, cy - 2f, ch);
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                expanded = !expanded;
                return true;
            }
            case InputEvent.KeyDown k -> {
                switch (k.key()) {
                    case ENTER, SPACE -> { expanded = !expanded; return true; }
                    case ESCAPE -> {
                        if (expanded) { expanded = false; return true; }
                    }
                    case DOWN -> {
                        cycleSelection(1);
                        return true;
                    }
                    case UP -> {
                        cycleSelection(-1);
                        return true;
                    }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    private void cycleSelection(int delta) {
        if (options.isEmpty()) return;
        int idx = options.indexOf(selected.peek());
        int next = idx < 0 ? 0 : Math.clamp(idx + delta, 0, options.size() - 1);
        selected.set(options.get(next));
    }

    @Override public A11yRole a11yRole() { return A11yRole.COMBO_BOX; }
    @Override public String a11yName() { return label; }
    @Override public String a11yValue() { T v = selected.peek(); return v == null ? "" : String.valueOf(v); }
    @Override public A11yState a11yState(UiContext ctx) { return super.a11yState(ctx).withExpanded(expanded); }
    @Override public Set<A11yAction> a11yActions() {
        return Set.of(A11yAction.CLICK, A11yAction.FOCUS, expanded ? A11yAction.COLLAPSE : A11yAction.EXPAND);
    }

    private final class PopupMenu extends UiNode {
        private int hoveredIdx = -1;

        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            return bounds().size();
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            Rect b = bounds();
            CornerRadius r = t.radiusMd();
            canvas.drawShadow(b, r, t.shadowLg());
            canvas.fillRoundedRect(b, r, t.surfaceElevated());
            canvas.strokeRoundedRect(b, r, new Stroke(t.border(), 1f));

            float itemH = 34f;
            T cur = selected.peek();
            for (int i = 0; i < options.size(); i++) {
                T opt = options.get(i);
                Rect itemR = new Rect(b.x() + 6f, b.y() + 6f + i * itemH, b.width() - 12f, itemH);
                boolean isSel = Objects.equals(cur, opt);
                if (isSel) {
                    canvas.fillRoundedRect(itemR, t.radiusSm(), t.primarySoft());
                } else if (i == hoveredIdx) {
                    canvas.fillRoundedRect(itemR, t.radiusSm(), t.surfaceMuted());
                }
                ShapedText st = ctx.textShaper().shape(String.valueOf(opt), t.fontBody(), itemR.width() - 20f, TextAlign.LEFT);
                canvas.drawText(st, itemR.x() + 10f, itemR.y() + (itemR.height() - st.height()) * 0.5f,
                        isSel ? t.primary() : t.textPrimary());
            }
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            Rect b = bounds();
            float itemH = 34f;
            switch (event) {
                case InputEvent.MouseMove m -> {
                    int idx = (int) Math.floor((m.y() - (b.y() + 6f)) / itemH);
                    int next = (idx >= 0 && idx < options.size()) ? idx : -1;
                    if (next != hoveredIdx) {
                        hoveredIdx = next;
                        ctx.requestFrame();
                    }
                    return true;
                }
                case InputEvent.MouseUp m when m.button() == MouseButton.LEFT -> {
                    int idx = (int) Math.floor((m.y() - (b.y() + 6f)) / itemH);
                    if (idx >= 0 && idx < options.size()) {
                        selected.set(options.get(idx));
                    }
                    expanded = false;
                    return true;
                }
                default -> {
                    return false;
                }
            }
        }
    }
}
