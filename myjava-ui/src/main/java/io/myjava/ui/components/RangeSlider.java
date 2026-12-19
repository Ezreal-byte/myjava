package io.myjava.ui.components;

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

/**
 * Dual-thumb RangeSlider selecting a [low, high] numeric interval.
 */
public final class RangeSlider extends UiNode {
    private static final float THUMB_R = 8.5f;
    private static final float TRACK_H = 6f;

    private final Signal<Float> low;
    private final Signal<Float> high;
    private final float min;
    private final float max;
    private int activeThumb = 0; // 1 = low, 2 = high

    public RangeSlider(Signal<Float> low, Signal<Float> high, float min, float max) {
        this.low = low;
        this.high = high;
        this.min = min;
        this.max = Math.max(min + 1f, max);
        layout.width = Length.FILL;
    }

    @Override public RangeSlider id(String testId) { super.id(testId); return this; }
    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 220f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(28f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        float trackX = b.x() + THUMB_R;
        float trackW = Math.max(1f, b.width() - THUMB_R * 2f);
        float trackY = b.centerY() - TRACK_H * 0.5f;
        CornerRadius tr = CornerRadius.all(TRACK_H * 0.5f);

        float nLow = Math.clamp((low.get() - min) / (max - min), 0f, 1f);
        float nHigh = Math.clamp((high.get() - min) / (max - min), nLow, 1f);
        float xLow = trackX + trackW * nLow;
        float xHigh = trackX + trackW * nHigh;

        canvas.fillRoundedRect(new Rect(trackX, trackY, trackW, TRACK_H), tr, t.surfaceMuted());
        canvas.fillRoundedRect(new Rect(xLow, trackY, Math.max(2f, xHigh - xLow), TRACK_H), tr, t.primary());

        drawThumb(canvas, xLow, b.centerY(), t);
        drawThumb(canvas, xHigh, b.centerY(), t);
    }

    private void drawThumb(Canvas c, float cx, float cy, Theme t) {
        c.fillCircle(cx, cy + 1f, THUMB_R, Color.hex("#00000024"));
        c.fillCircle(cx, cy, THUMB_R, t.surface());
        c.strokeCircle(cx, cy, THUMB_R, new Stroke(t.primary(), 2.2f));
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        float trackX = bounds().x() + THUMB_R;
        float trackW = Math.max(1f, bounds().width() - THUMB_R * 2f);

        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> {
                float val = min + Math.clamp((m.x() - trackX) / trackW, 0f, 1f) * (max - min);
                float dLow = Math.abs(val - low.peek());
                float dHigh = Math.abs(val - high.peek());
                activeThumb = dLow <= dHigh ? 1 : 2;
                applyValue(val);
                return true;
            }
            case InputEvent.MouseMove m when activeThumb != 0 && ctx.isActive(this) -> {
                float val = min + Math.clamp((m.x() - trackX) / trackW, 0f, 1f) * (max - min);
                applyValue(val);
                return true;
            }
            case InputEvent.MouseUp _ -> {
                activeThumb = 0;
                return true;
            }
            default -> { return false; }
        }
    }

    private void applyValue(float v) {
        float rounded = Math.round(v);
        if (activeThumb == 1) {
            low.set(Math.clamp(rounded, min, high.peek()));
        } else if (activeThumb == 2) {
            high.set(Math.clamp(rounded, low.peek(), max));
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.SLIDER; }
    @Override public String a11yValue() { return Math.round(low.peek()) + " - " + Math.round(high.peek()); }
}
