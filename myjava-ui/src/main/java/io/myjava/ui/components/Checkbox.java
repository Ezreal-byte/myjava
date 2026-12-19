package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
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
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

public final class Checkbox extends UiNode {
    private static final float BOX_SIZE = 19f;
    private final Signal<Boolean> checked;
    private String label = "";

    public Checkbox(Signal<Boolean> checked, String label) {
        this.checked = checked;
        this.label = label == null ? "" : label;
    }

    public Checkbox label(String label) { this.label = label == null ? "" : label; return this; }
    @Override public Checkbox id(String testId) { super.id(testId); return this; }
    @Override public Checkbox disabled(boolean d) { super.disabled(d); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        ShapedText st = ctx.textShaper().shape(label, ctx.theme().fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float w = BOX_SIZE + (label.isEmpty() ? 0f : 10f + st.width());
        float h = Math.max(26f, st.height() + 4f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        boolean isChecked = Boolean.TRUE.equals(checked.get());
        boolean hovered = !isDisabled() && ctx.isHovered(this);
        boolean focused = ctx.focusManager().isFocused(this);
        Rect b = bounds();
        float by = b.y() + (b.height() - BOX_SIZE) * 0.5f;
        Rect box = new Rect(b.x(), by, BOX_SIZE, BOX_SIZE);
        CornerRadius cr = CornerRadius.all(5f);

        if (isChecked) {
            canvas.fillRoundedRect(box, cr, hovered ? t.primaryHover() : t.primary());
            // Crisp checkmark strokes
            Stroke tick = new Stroke(t.textOnPrimary(), 2.2f);
            canvas.drawLine(box.x() + 4.5f, box.y() + 10.0f, box.x() + 8.0f, box.y() + 13.5f, tick);
            canvas.drawLine(box.x() + 8.0f, box.y() + 13.5f, box.x() + 14.8f, box.y() + 5.8f, tick);
        } else {
            canvas.fillRoundedRect(box, cr, t.surface());
            canvas.strokeRoundedRect(box, cr, new Stroke(hovered ? t.primary() : t.borderStrong(), 1.5f));
        }

        if (focused && ctx.focusManager().isKeyboardFocusVisible()) {
            canvas.strokeRoundedRect(box.expand(2.5f), CornerRadius.all(7f), new Stroke(t.focusRing(), 2f));
        }

        if (!label.isEmpty()) {
            ShapedText st = ctx.textShaper().shape(label, t.fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
            float ty = b.y() + (b.height() - st.height()) * 0.5f;
            canvas.drawText(st, box.right() + 10f, ty, isDisabled() ? t.textMuted() : t.textPrimary());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                toggle();
                return true;
            }
            case InputEvent.KeyDown k when (k.key() == KeyCode.SPACE || k.key() == KeyCode.ENTER) -> {
                toggle();
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void toggle() {
        checked.set(!Boolean.TRUE.equals(checked.peek()));
    }

    @Override public A11yRole a11yRole() { return A11yRole.CHECKBOX; }
    @Override public String a11yName() { return label; }
    @Override public A11yState a11yState(UiContext ctx) {
        return super.a11yState(ctx).withChecked(Boolean.TRUE.equals(checked.peek()));
    }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
}
