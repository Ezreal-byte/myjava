package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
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

public final class SegmentedControl<T> extends FlexBox {
    public SegmentedControl(Signal<T> selected, List<T> options) {
        super(FlexDirection.ROW);
        padding(3f);
        gap(3f);
        radius(9f);
        background(Theme::surfaceMuted);
        border(Theme::border, 1f);
        for (T opt : options) {
            addChildInternal(new SegmentItem<>(selected, opt));
        }
    }

    private static final class SegmentItem<T> extends UiNode {
        private final Signal<T> selected;
        private final T option;

        SegmentItem(Signal<T> selected, T option) {
            this.selected = selected;
            this.option = option;
        }

        @Override public boolean isFocusable() { return true; }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            ShapedText st = ctx.textShaper().shape(String.valueOf(option),
                    ctx.theme().fontSmall().withWeight(FontSpec.WEIGHT_MEDIUM), Float.POSITIVE_INFINITY, TextAlign.LEFT);
            return new Size(constraints.clampWidth(st.width() + 24f), constraints.clampHeight(28f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            boolean sel = Objects.equals(selected.get(), option);
            Rect b = bounds();
            if (sel) {
                canvas.drawShadow(b, CornerRadius.all(6f), t.shadowSm());
                canvas.fillRoundedRect(b, CornerRadius.all(6f), t.surface());
            } else if (ctx.isHovered(this)) {
                canvas.fillRoundedRect(b, CornerRadius.all(6f), t.surface().withAlpha(0.5f));
            }
            ShapedText st = ctx.textShaper().shape(String.valueOf(option),
                    t.fontSmall().withWeight(sel ? FontSpec.WEIGHT_SEMIBOLD : FontSpec.WEIGHT_MEDIUM),
                    Float.POSITIVE_INFINITY, TextAlign.LEFT);
            canvas.drawText(st, b.centerX() - st.width() * 0.5f, b.centerY() - st.height() * 0.5f,
                    sel ? t.primary() : t.textSecondary());
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
                selected.set(option);
                return true;
            }
            return false;
        }

        @Override public A11yRole a11yRole() { return A11yRole.RADIO; }
        @Override public String a11yName() { return String.valueOf(option); }
        @Override public A11yState a11yState(UiContext ctx) { return super.a11yState(ctx).withSelected(Objects.equals(selected.peek(), option)); }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT); }
    }
}
