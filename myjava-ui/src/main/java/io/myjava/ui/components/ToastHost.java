package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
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
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Stackable bottom-right Toast notification host.
 */
public final class ToastHost extends UiNode {
    public record ToastItem(long id, String title, String message, Alert.Tone tone) {}

    private static final AtomicLong SEQ = new AtomicLong(1);
    private static final float TOAST_W = 320f;
    private static final float TOAST_H = 62f;
    private static final float GAP = 10f;

    private final Signal<List<ToastItem>> toasts = Signal.of(List.of());

    public void push(String title, String message, Alert.Tone tone) {
        List<ToastItem> next = new ArrayList<>(toasts.peek());
        next.add(new ToastItem(SEQ.getAndIncrement(), title, message, tone == null ? Alert.Tone.INFO : tone));
        if (next.size() > 4) next.removeFirst();
        toasts.set(List.copyOf(next));
    }

    public void dismiss(long id) {
        List<ToastItem> next = toasts.peek().stream().filter(it -> it.id() != id).toList();
        toasts.set(next);
    }

    public void clearAll() {
        toasts.set(List.of());
    }

    public int count() {
        return toasts.peek().size();
    }

    @Override
    public boolean isVisible() {
        return !toasts.get().isEmpty();
    }

    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 800f,
                Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 600f
        );
    }

    @Override
    public UiNode hitTest(float x, float y) {
        if (!isVisible()) return null;
        List<ToastItem> items = toasts.peek();
        for (int i = 0; i < items.size(); i++) {
            if (toastRect(i, items.size()).contains(x, y)) return this;
        }
        return null;
    }

    private Rect toastRect(int index, int total) {
        Rect b = bounds();
        int fromBottom = total - 1 - index;
        float tx = b.right() - TOAST_W - 20f;
        float ty = b.bottom() - 48f - (fromBottom + 1) * TOAST_H - fromBottom * GAP;
        return new Rect(tx, ty, TOAST_W, TOAST_H);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        List<ToastItem> items = toasts.get();
        if (items.isEmpty()) return;
        Theme t = ctx.theme();
        for (int i = 0; i < items.size(); i++) {
            ToastItem it = items.get(i);
            Rect r = toastRect(i, items.size());
            Color accent = switch (it.tone()) {
                case SUCCESS -> t.success();
                case WARNING -> t.warning();
                case DANGER -> t.danger();
                case INFO -> t.primary();
            };
            canvas.drawShadow(r, t.radiusMd(), t.shadowLg());
            canvas.fillRoundedRect(r, t.radiusMd(), t.surfaceElevated());
            canvas.strokeRoundedRect(r, t.radiusMd(), new Stroke(accent.withAlpha(0.45f), 1.2f));
            canvas.fillRoundedRect(new Rect(r.x() + 1f, r.y() + 8f, 3.5f, r.height() - 16f),
                    CornerRadius.all(2f), accent);

            ShapedText tt = ctx.textShaper().shape(it.title(), t.fontBody().withWeight(FontSpec.WEIGHT_SEMIBOLD),
                    r.width() - 48f, TextAlign.LEFT);
            canvas.drawText(tt, r.x() + 16f, r.y() + 10f, t.textPrimary());

            ShapedText mt = ctx.textShaper().shape(it.message(), t.fontSmall(), r.width() - 48f, TextAlign.LEFT);
            canvas.drawText(mt, r.x() + 16f, r.y() + 32f, t.textSecondary());

            Icon.drawIcon(canvas, Icon.Kind.CLOSE, new Rect(r.right() - 26f, r.y() + 12f, 12f, 12f), t.textMuted());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT) {
            List<ToastItem> items = toasts.peek();
            for (int i = 0; i < items.size(); i++) {
                if (toastRect(i, items.size()).contains(m.x(), m.y())) {
                    dismiss(items.get(i).id());
                    return true;
                }
            }
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.GROUP; }
    @Override public String a11yName() {
        List<ToastItem> list = toasts.peek();
        return list.isEmpty() ? "" : list.getLast().title() + ": " + list.getLast().message();
    }
}
