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
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Numeric stepper input with decrement/increment buttons and Up/Down arrow support.
 */
public final class NumberInput extends UiNode {
    private static final float BTN_W = 34f;
    private final Signal<Integer> value;
    private final int min;
    private final int max;
    private final int step;
    private String label = "Number";

    public NumberInput(Signal<Integer> value, int min, int max, int step) {
        this.value = value;
        this.min = min;
        this.max = Math.max(min, max);
        this.step = Math.max(1, step);
        width(156f);
    }

    public NumberInput label(String l) { this.label = l; return this; }
    @Override public NumberInput id(String testId) { super.id(testId); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(), 156f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(38f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        boolean focused = ctx.focusManager().isFocused(this);
        int cur = value.get() == null ? min : value.get();

        canvas.fillRoundedRect(b, r, t.surface());
        canvas.strokeRoundedRect(b, r, new Stroke(focused ? t.primary() : t.border(), focused ? 1.6f : 1f));

        // Left minus button & Right plus button
        Rect leftBtn = new Rect(b.x(), b.y(), BTN_W, b.height());
        Rect rightBtn = new Rect(b.right() - BTN_W, b.y(), BTN_W, b.height());
        canvas.drawLine(leftBtn.right(), b.y() + 6f, leftBtn.right(), b.bottom() - 6f, new Stroke(t.border(), 1f));
        canvas.drawLine(rightBtn.x(), b.y() + 6f, rightBtn.x(), b.bottom() - 6f, new Stroke(t.border(), 1f));

        Icon.drawIcon(canvas, Icon.Kind.MINUS, new Rect(leftBtn.centerX() - 7f, leftBtn.centerY() - 7f, 14f, 14f),
                cur <= min ? t.textMuted() : t.textPrimary());
        Icon.drawIcon(canvas, Icon.Kind.PLUS, new Rect(rightBtn.centerX() - 7f, rightBtn.centerY() - 7f, 14f, 14f),
                cur >= max ? t.textMuted() : t.textPrimary());

        String txt = String.valueOf(cur);
        ShapedText st = ctx.textShaper().shape(txt, t.fontMono().withWeight(FontSpec.WEIGHT_SEMIBOLD), Float.POSITIVE_INFINITY, TextAlign.CENTER);
        canvas.drawText(st, b.centerX() - st.width() * 0.5f, b.y() + (b.height() - st.height()) * 0.5f, t.textPrimary());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        int cur = value.peek() == null ? min : value.peek();
        switch (event) {
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                if (m.x() < bounds().x() + BTN_W) {
                    value.set(Math.clamp(cur - step, min, max));
                } else if (m.x() > bounds().right() - BTN_W) {
                    value.set(Math.clamp(cur + step, min, max));
                }
                return true;
            }
            case InputEvent.KeyDown k -> {
                switch (k.key()) {
                    case UP, RIGHT -> { value.set(Math.clamp(cur + step, min, max)); return true; }
                    case DOWN, LEFT -> { value.set(Math.clamp(cur - step, min, max)); return true; }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT_INPUT; }
    @Override public String a11yName() { return label; }
    @Override public String a11yValue() { return String.valueOf(value.peek()); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.INCREMENT, A11yAction.DECREMENT, A11yAction.FOCUS); }
}
