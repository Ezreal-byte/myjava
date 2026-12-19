package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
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
 * Interactive 5-star rating widget bound to {@link Signal}{@code <Integer>}.
 */
public final class Rating extends UiNode {
    private static final float STAR_SIZE = 24f;
    private static final float GAP = 6f;

    private final Signal<Integer> value;
    private final int maxStars;
    private int hoverStar = 0;

    public Rating(Signal<Integer> value, int maxStars) {
        this.value = value;
        this.maxStars = Math.max(1, maxStars);
    }

    @Override public Rating id(String testId) { super.id(testId); return this; }
    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = maxStars * STAR_SIZE + (maxStars - 1) * GAP;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(STAR_SIZE + 4f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        int cur = value.get() == null ? 0 : value.get();
        int lit = (ctx.isHovered(this) && hoverStar > 0) ? hoverStar : cur;

        for (int i = 1; i <= maxStars; i++) {
            float sx = b.x() + (i - 1) * (STAR_SIZE + GAP);
            Rect sb = new Rect(sx, b.y() + 2f, STAR_SIZE, STAR_SIZE);
            boolean active = i <= lit;
            if (active) {
                canvas.fillCircle(sb.centerX(), sb.centerY(), STAR_SIZE * 0.42f, t.warningSoft());
            }
            Icon.drawIcon(canvas, Icon.Kind.STAR, sb, active ? t.warning() : t.borderStrong());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseMove m -> {
                int idx = Math.clamp((int) Math.floor((m.x() - bounds().x()) / (STAR_SIZE + GAP)) + 1, 1, maxStars);
                if (idx != hoverStar) {
                    hoverStar = idx;
                    ctx.requestFrame();
                }
                return true;
            }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                int idx = Math.clamp((int) Math.floor((m.x() - bounds().x()) / (STAR_SIZE + GAP)) + 1, 1, maxStars);
                value.set(idx);
                return true;
            }
            case InputEvent.KeyDown k -> {
                int cur = value.peek() == null ? 0 : value.peek();
                switch (k.key()) {
                    case RIGHT, UP -> { value.set(Math.min(maxStars, cur + 1)); return true; }
                    case LEFT, DOWN -> { value.set(Math.max(0, cur - 1)); return true; }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.SLIDER; }
    @Override public String a11yName() { return "Rating"; }
    @Override public String a11yValue() { return value.peek() + "/" + maxStars; }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.INCREMENT, A11yAction.DECREMENT, A11yAction.FOCUS); }
}
