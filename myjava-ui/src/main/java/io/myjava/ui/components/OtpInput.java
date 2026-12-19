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
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Multi-cell OTP / Verification Code input (e.g. 6 digits).
 */
public final class OtpInput extends UiNode {
    private static final float CELL_W = 34f;
    private static final float CELL_H = 40f;
    private static final float GAP = 6f;

    private final Signal<String> code;
    private final int length;

    public OtpInput(Signal<String> code, int length) {
        this.code = code;
        this.length = Math.clamp(length, 4, 8);
    }

    @Override public OtpInput id(String testId) { super.id(testId); return this; }
    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.TEXT; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = length * CELL_W + (length - 1) * GAP;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(CELL_H));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        boolean focused = ctx.focusManager().isFocused(this);
        String val = code.get() == null ? "" : code.get();
        int activeIdx = Math.min(val.length(), length - 1);

        for (int i = 0; i < length; i++) {
            Rect cell = new Rect(b.x() + i * (CELL_W + GAP), b.y(), CELL_W, CELL_H);
            boolean isActive = focused && i == activeIdx;
            canvas.fillRoundedRect(cell, CornerRadius.all(9f), t.surface());
            canvas.strokeRoundedRect(cell, CornerRadius.all(9f),
                    new Stroke(isActive ? t.primary() : t.border(), isActive ? 1.8f : 1f));
            if (isActive) {
                canvas.strokeRoundedRect(cell.expand(2f), CornerRadius.all(11f), new Stroke(t.focusRing(), 2f));
            }
            if (i < val.length()) {
                ShapedText ch = ctx.textShaper().shape(String.valueOf(val.charAt(i)),
                        t.fontHeading().withFamily(FontSpec.MONO_FAMILY), Float.POSITIVE_INFINITY, TextAlign.CENTER);
                canvas.drawText(ch, cell.centerX() - ch.width() * 0.5f, cell.centerY() - ch.height() * 0.5f, t.textPrimary());
            }
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        String cur = code.peek() == null ? "" : code.peek();
        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> { return true; }
            case InputEvent.CharInput ch -> {
                for (int i = 0; i < ch.text().length(); i++) {
                    char c = ch.text().charAt(i);
                    if (Character.isLetterOrDigit(c) && cur.length() < length) {
                        cur = cur + Character.toUpperCase(c);
                    }
                }
                code.set(cur);
                return true;
            }
            case InputEvent.KeyDown k when k.key() == KeyCode.BACKSPACE -> {
                if (!cur.isEmpty()) {
                    code.set(cur.substring(0, cur.length() - 1));
                }
                return true;
            }
            default -> { return false; }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT_INPUT; }
    @Override public String a11yName() { return "Verification Code"; }
    @Override public String a11yValue() { return code.peek(); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.FOCUS, A11yAction.SET_VALUE); }
}
