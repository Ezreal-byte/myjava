package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.Stroke;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

public final class Slider extends UiNode {
    private static final float THUMB_R = 9f;
    private static final float TRACK_H = 6f;

    private final Signal<Float> value;
    private final float min;
    private final float max;
    private final float step;
    private String label = "Slider";

    public Slider(Signal<Float> value, float min, float max, float step) {
        this.value = value;
        this.min = min;
        this.max = Math.max(min + 0.0001f, max);
        this.step = step;
        layout.width = Length.FILL;
    }

    public Slider label(String label) { this.label = label; return this; }
    @Override public Slider id(String testId) { super.id(testId); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    private float normalized() {
        Float v = value.get();
        float cur = v == null ? min : v;
        return Math.clamp((cur - min) / (max - min), 0f, 1f);
    }

    private void setFromNormalized(float t) {
        float raw = min + Math.clamp(t, 0f, 1f) * (max - min);
        if (step > 0f) {
            raw = min + Math.round((raw - min) / step) * step;
        }
        value.set(Math.clamp(raw, min, max));
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 200f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(28f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        float norm = normalized();
        boolean hovered = ctx.isHovered(this);
        boolean active = ctx.isActive(this);
        boolean focused = ctx.focusManager().isFocused(this);

        float trackX = b.x() + THUMB_R;
        float trackW = Math.max(1f, b.width() - THUMB_R * 2f);
        float trackY = b.centerY() - TRACK_H * 0.5f;
        CornerRadius tr = CornerRadius.all(TRACK_H * 0.5f);

        canvas.fillRoundedRect(new Rect(trackX, trackY, trackW, TRACK_H), tr, t.surfaceMuted());
        float fillW = trackW * norm;
        if (fillW > 0.5f) {
            canvas.fillRoundedRect(new Rect(trackX, trackY, fillW, TRACK_H), tr, t.primary());
        }

        float thumbCx = trackX + fillW;
        float thumbCy = b.centerY();
        if (hovered || active || focused) {
            canvas.fillCircle(thumbCx, thumbCy, THUMB_R + 5f, t.primary().withAlpha(0.18f));
        }
        canvas.fillCircle(thumbCx, thumbCy + 1f, THUMB_R, Color.hex("#00000028"));
        canvas.fillCircle(thumbCx, thumbCy, THUMB_R, t.surface());
        canvas.strokeCircle(thumbCx, thumbCy, THUMB_R, new Stroke(t.primary(), 2.5f));
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> {
                updateFromPointer(m.x());
                return true;
            }
            case InputEvent.MouseMove m when ctx.isActive(this) -> {
                updateFromPointer(m.x());
                return true;
            }
            case InputEvent.KeyDown k -> {
                float delta = step > 0f ? step : (max - min) * 0.05f;
                switch (k.key()) {
                    case RIGHT, UP -> { value.set(Math.clamp(value.peek() + delta, min, max)); return true; }
                    case LEFT, DOWN -> { value.set(Math.clamp(value.peek() - delta, min, max)); return true; }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    private void updateFromPointer(float mx) {
        float trackX = bounds().x() + THUMB_R;
        float trackW = Math.max(1f, bounds().width() - THUMB_R * 2f);
        setFromNormalized((mx - trackX) / trackW);
    }

    @Override public A11yRole a11yRole() { return A11yRole.SLIDER; }
    @Override public String a11yName() { return label; }
    @Override public String a11yValue() { return String.format("%.1f", value.peek()); }
    @Override public Set<A11yAction> a11yActions() {
        return Set.of(A11yAction.FOCUS, A11yAction.INCREMENT, A11yAction.DECREMENT);
    }
}
