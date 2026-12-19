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
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

public final class Switch extends UiNode {
    private static final float TRACK_W = 42f;
    private static final float TRACK_H = 24f;
    private final Signal<Boolean> on;
    private String label = "";

    public Switch(Signal<Boolean> on, String label) {
        this.on = on;
        this.label = label == null ? "" : label;
    }

    public Switch label(String label) { this.label = label == null ? "" : label; return this; }
    @Override public Switch id(String testId) { super.id(testId); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        ShapedText st = ctx.textShaper().shape(label, ctx.theme().fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float w = TRACK_W + (label.isEmpty() ? 0f : 10f + st.width());
        float h = Math.max(TRACK_H + 4f, st.height() + 4f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        boolean isOn = Boolean.TRUE.equals(on.get());
        boolean hovered = !isDisabled() && ctx.isHovered(this);
        boolean focused = ctx.focusManager().isFocused(this);
        Rect b = bounds();
        float ty = b.y() + (b.height() - TRACK_H) * 0.5f;
        Rect track = new Rect(b.x(), ty, TRACK_W, TRACK_H);
        CornerRadius pill = CornerRadius.all(TRACK_H * 0.5f);

        Color trackBg = isOn
                ? (hovered ? t.primaryHover() : t.primary())
                : (hovered ? t.borderStrong() : t.surfaceMuted());
        canvas.fillRoundedRect(track, pill, trackBg);
        if (!isOn) {
            canvas.strokeRoundedRect(track, pill, new Stroke(t.borderStrong(), 1f));
        }

        if (focused && ctx.focusManager().isKeyboardFocusVisible()) {
            canvas.strokeRoundedRect(track.expand(2.5f), CornerRadius.all(TRACK_H * 0.5f + 2f), new Stroke(t.focusRing(), 2f));
        }

        float thumbR = 8.5f;
        float thumbCx = isOn ? (track.right() - 12f) : (track.x() + 12f);
        float thumbCy = track.centerY();
        canvas.fillCircle(thumbCx, thumbCy + 0.8f, thumbR, Color.hex("#00000028"));
        canvas.fillCircle(thumbCx, thumbCy, thumbR, Color.WHITE);

        if (!label.isEmpty()) {
            ShapedText st = ctx.textShaper().shape(label, t.fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
            float ly = b.y() + (b.height() - st.height()) * 0.5f;
            canvas.drawText(st, track.right() + 10f, ly, isDisabled() ? t.textMuted() : t.textPrimary());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                on.set(!Boolean.TRUE.equals(on.peek()));
                return true;
            }
            case InputEvent.KeyDown k when (k.key() == KeyCode.SPACE || k.key() == KeyCode.ENTER) -> {
                on.set(!Boolean.TRUE.equals(on.peek()));
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.SWITCH; }
    @Override public String a11yName() { return label; }
    @Override public A11yState a11yState(UiContext ctx) {
        return super.a11yState(ctx).withChecked(Boolean.TRUE.equals(on.peek()));
    }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
}
