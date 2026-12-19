package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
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
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;

/**
 * Interactive multi-step wizard Stepper indicator bound to {@link Signal}{@code <Integer>}.
 */
public final class Stepper extends UiNode {
    private final List<String> steps;
    private final Signal<Integer> activeStep;

    public Stepper(List<String> steps, Signal<Integer> activeStep) {
        this.steps = List.copyOf(steps);
        this.activeStep = activeStep;
        layout.width = Length.FILL;
    }

    @Override public Stepper id(String testId) { super.id(testId); return this; }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 420f;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(52f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (steps.isEmpty()) return;
        Theme t = ctx.theme();
        Rect b = bounds();
        int cur = activeStep.get() == null ? 0 : activeStep.get();
        float slotW = b.width() / steps.size();
        float circleY = b.y() + 14f;
        float r = 12f;

        for (int i = 0; i < steps.size(); i++) {
            float cx = b.x() + i * slotW + slotW * 0.5f;
            if (i < steps.size() - 1) {
                float nextCx = b.x() + (i + 1) * slotW + slotW * 0.5f;
                canvas.drawLine(cx + r + 4f, circleY, nextCx - r - 4f, circleY,
                        new Stroke(i < cur ? t.primary() : t.border(), 2f));
            }
            boolean done = i < cur;
            boolean active = i == cur;
            if (done || active) {
                canvas.fillCircle(cx, circleY, r, t.primary());
            } else {
                canvas.fillCircle(cx, circleY, r, t.surface());
                canvas.strokeCircle(cx, circleY, r, new Stroke(t.borderStrong(), 1.5f));
            }
            if (done) {
                Icon.drawIcon(canvas, Icon.Kind.CHECK, new Rect(cx - 6f, circleY - 6f, 12f, 12f), t.textOnPrimary());
            } else {
                ShapedText num = ctx.textShaper().shape(String.valueOf(i + 1), t.fontSmall().withWeight(FontSpec.WEIGHT_BOLD), 24f, TextAlign.CENTER);
                canvas.drawText(num, cx - num.width() * 0.5f, circleY - num.height() * 0.5f,
                        active ? t.textOnPrimary() : t.textMuted());
            }

            ShapedText lbl = ctx.textShaper().shape(steps.get(i),
                    t.fontSmall().withWeight(active ? FontSpec.WEIGHT_SEMIBOLD : FontSpec.WEIGHT_REGULAR), slotW - 8f, TextAlign.CENTER);
            canvas.drawText(lbl, cx - lbl.width() * 0.5f, circleY + r + 6f,
                    active ? t.primary() : t.textSecondary());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
            int idx = Math.clamp((int) Math.floor((m.x() - bounds().x()) / (bounds().width() / steps.size())), 0, steps.size() - 1);
            activeStep.set(idx);
            return true;
        }
        return false;
    }
}
