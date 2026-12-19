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
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class RadioGroup<T> extends FlexBox {
    public RadioGroup(Signal<T> selected, List<T> options, boolean horizontal) {
        super(horizontal ? FlexDirection.ROW : FlexDirection.COLUMN);
        gap(horizontal ? 18f : 10f);
        for (T opt : options) {
            addChildInternal(new RadioItem<>(selected, opt));
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.RADIO_GROUP; }

    private static final class RadioItem<T> extends UiNode {
        private static final float CIRCLE_R = 9f;
        private final Signal<T> selected;
        private final T option;

        RadioItem(Signal<T> selected, T option) {
            this.selected = selected;
            this.option = option;
        }

        @Override public boolean isFocusable() { return !isDisabled(); }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            ShapedText st = ctx.textShaper().shape(String.valueOf(option), ctx.theme().fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
            return new Size(
                    constraints.clampWidth(CIRCLE_R * 2f + 9f + st.width()),
                    constraints.clampHeight(Math.max(24f, st.height() + 4f))
            );
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            boolean isSel = Objects.equals(selected.get(), option);
            boolean hovered = ctx.isHovered(this);
            boolean focused = ctx.focusManager().isFocused(this);
            Rect b = bounds();
            float cx = b.x() + CIRCLE_R;
            float cy = b.centerY();

            canvas.fillCircle(cx, cy, CIRCLE_R, t.surface());
            canvas.strokeCircle(cx, cy, CIRCLE_R, new Stroke(isSel || hovered ? t.primary() : t.borderStrong(), isSel ? 2f : 1.5f));
            if (isSel) {
                canvas.fillCircle(cx, cy, 4.5f, t.primary());
            }
            if (focused && ctx.focusManager().isKeyboardFocusVisible()) {
                canvas.strokeRoundedRect(new Rect(cx - CIRCLE_R - 2.5f, cy - CIRCLE_R - 2.5f, (CIRCLE_R + 2.5f) * 2f, (CIRCLE_R + 2.5f) * 2f),
                        CornerRadius.all(CIRCLE_R + 2.5f), new Stroke(t.focusRing(), 2f));
            }
            ShapedText st = ctx.textShaper().shape(String.valueOf(option), t.fontBody(), Float.POSITIVE_INFINITY, TextAlign.LEFT);
            canvas.drawText(st, cx + CIRCLE_R + 9f, b.y() + (b.height() - st.height()) * 0.5f, t.textPrimary());
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            switch (event) {
                case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                    selected.set(option);
                    return true;
                }
                case InputEvent.KeyDown k when (k.key() == KeyCode.SPACE || k.key() == KeyCode.ENTER) -> {
                    selected.set(option);
                    return true;
                }
                default -> {
                    return false;
                }
            }
        }

        @Override public A11yRole a11yRole() { return A11yRole.RADIO; }
        @Override public String a11yName() { return String.valueOf(option); }
        @Override public A11yState a11yState(UiContext ctx) {
            return super.a11yState(ctx).withChecked(Objects.equals(selected.peek(), option));
        }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
    }
}
