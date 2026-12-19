package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Viewport-virtualized selectable ListView supporting large item counts with O(visible) rendering.
 */
public final class ListView<T> extends UiNode {
    private static final float ROW_H = 40f;
    private static final float SCROLLBAR_W = 6f;

    private final List<T> items;
    private final Signal<Integer> selectedIndex;
    private final Function<T, String> titleFn;
    private final Function<T, String> subtitleFn;
    private float scrollY = 0f;
    private int hoveredIdx = -1;
    private String ariaLabel = "List";

    public ListView(List<T> items, Signal<Integer> selectedIndex, Function<T, String> titleFn, Function<T, String> subtitleFn) {
        this.items = List.copyOf(items);
        this.selectedIndex = selectedIndex;
        this.titleFn = titleFn;
        this.subtitleFn = subtitleFn;
        layout.width = Length.FILL;
        layout.height = Length.px(260f);
    }

    public ListView<T> label(String label) { this.ariaLabel = label; return this; }
    @Override public ListView<T> id(String testId) { super.id(testId); return this; }
    @Override public ListView<T> height(float px) { super.height(px); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 320f);
        float h = layout.resolveHeight(constraints.maxHeight(), 260f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        boolean focused = ctx.focusManager().isFocused(this);

        canvas.fillRoundedRect(b, r, t.surface());
        canvas.strokeRoundedRect(b, r, new Stroke(focused ? t.primary() : t.border(), focused ? 1.5f : 1f));

        float totalH = items.size() * ROW_H;
        float maxScroll = Math.max(0f, totalH - (b.height() - 8f));
        scrollY = Math.clamp(scrollY, 0f, maxScroll);

        Rect inner = new Rect(b.x() + 4f, b.y() + 4f, Math.max(1f, b.width() - 8f), Math.max(1f, b.height() - 8f));
        canvas.save();
        canvas.clipRect(inner);

        Integer selObj = selectedIndex.get();
        int sel = selObj == null ? -1 : selObj;

        // Only paint visible rows (O(visible) virtualization!)
        int first = Math.max(0, (int) Math.floor(scrollY / ROW_H));
        int last = Math.min(items.size() - 1, (int) Math.ceil((scrollY + inner.height()) / ROW_H));

        FontSpec titleFont = t.fontBody().withWeight(FontSpec.WEIGHT_MEDIUM);
        FontSpec subFont = t.fontSmall();

        for (int i = first; i <= last; i++) {
            T item = items.get(i);
            float ry = inner.y() + i * ROW_H - scrollY;
            Rect rowR = new Rect(inner.x() + 2f, ry + 2f, Math.max(1f, inner.width() - SCROLLBAR_W - 8f), ROW_H - 4f);
            boolean isSel = (i == sel);
            if (isSel) {
                canvas.fillRoundedRect(rowR, t.radiusSm(), t.primarySoft());
                canvas.fillRoundedRect(new Rect(rowR.x(), rowR.y() + 6f, 3f, rowR.height() - 12f),
                        CornerRadius.all(1.5f), t.primary());
            } else if (i == hoveredIdx) {
                canvas.fillRoundedRect(rowR, t.radiusSm(), t.surfaceMuted());
            }

            String title = titleFn.apply(item);
            ShapedText ts = ctx.textShaper().shape(title, titleFont, rowR.width() - 140f, TextAlign.LEFT);
            canvas.drawText(ts, rowR.x() + 12f, rowR.y() + (rowR.height() - ts.height()) * 0.5f,
                    isSel ? t.primary() : t.textPrimary());

            if (subtitleFn != null) {
                String sub = subtitleFn.apply(item);
                if (sub != null && !sub.isEmpty()) {
                    ShapedText ss = ctx.textShaper().shape(sub, subFont, 120f, TextAlign.RIGHT);
                    canvas.drawText(ss, rowR.right() - ss.width() - 10f, rowR.y() + (rowR.height() - ss.height()) * 0.5f, t.textMuted());
                }
            }
        }

        if (maxScroll > 0f) {
            float trackH = inner.height();
            float thumbH = Math.max(24f, trackH * (inner.height() / totalH));
            float thumbY = inner.y() + (trackH - thumbH) * (scrollY / maxScroll);
            canvas.fillRoundedRect(new Rect(inner.right() - SCROLLBAR_W, thumbY, SCROLLBAR_W, thumbH),
                    CornerRadius.all(3f), t.borderStrong().withAlpha(0.7f));
        }

        canvas.restore();
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (items.isEmpty()) return false;
        Rect inner = new Rect(bounds().x() + 4f, bounds().y() + 4f, bounds().width() - 8f, bounds().height() - 8f);
        float maxScroll = Math.max(0f, items.size() * ROW_H - inner.height());

        switch (event) {
            case InputEvent.MouseMove m -> {
                int idx = (int) Math.floor((m.y() - inner.y() + scrollY) / ROW_H);
                int next = (idx >= 0 && idx < items.size()) ? idx : -1;
                if (next != hoveredIdx) {
                    hoveredIdx = next;
                    ctx.requestFrame();
                }
                return true;
            }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && inner.contains(m.x(), m.y()) -> {
                int idx = (int) Math.floor((m.y() - inner.y() + scrollY) / ROW_H);
                if (idx >= 0 && idx < items.size()) {
                    selectedIndex.set(idx);
                    return true;
                }
            }
            case InputEvent.MouseWheel w -> {
                if (maxScroll <= 0f) return false;
                scrollY = Math.clamp(scrollY + w.deltaY(), 0f, maxScroll);
                return true;
            }
            case InputEvent.KeyDown k -> {
                Integer curObj = selectedIndex.peek();
                int cur = curObj == null ? 0 : curObj;
                switch (k.key()) {
                    case DOWN -> {
                        int next = Math.min(items.size() - 1, cur + 1);
                        selectedIndex.set(next);
                        ensureVisible(next, inner.height(), maxScroll);
                        return true;
                    }
                    case UP -> {
                        int next = Math.max(0, cur - 1);
                        selectedIndex.set(next);
                        ensureVisible(next, inner.height(), maxScroll);
                        return true;
                    }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    private void ensureVisible(int idx, float viewH, float maxScroll) {
        float top = idx * ROW_H;
        float bottom = top + ROW_H;
        if (top < scrollY) scrollY = top;
        else if (bottom > scrollY + viewH) scrollY = Math.clamp(bottom - viewH, 0f, maxScroll);
    }

    @Override public A11yRole a11yRole() { return A11yRole.LIST; }
    @Override public String a11yName() { return ariaLabel; }
    @Override public String a11yValue() {
        Integer sel = selectedIndex.peek();
        if (sel != null && sel >= 0 && sel < items.size()) {
            return titleFn.apply(items.get(sel));
        }
        return "";
    }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT, A11yAction.FOCUS); }
}
