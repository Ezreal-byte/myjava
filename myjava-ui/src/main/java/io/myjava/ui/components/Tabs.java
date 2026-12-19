package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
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
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Set;

/**
 * Modern segmented pill tab bar bound to an active index {@link Signal}.
 */
public final class Tabs extends FlexBox {
    public Tabs(Signal<Integer> activeIndex, List<String> labels) {
        super(FlexDirection.ROW);
        padding(4f);
        gap(4f);
        radius(10f);
        background(Theme::surfaceMuted);
        border(Theme::border, 1f);
        for (int i = 0; i < labels.size(); i++) {
            addChildInternal(new TabButton(activeIndex, i, labels.get(i)));
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.TAB_LIST; }

    private static final class TabButton extends UiNode {
        private final Signal<Integer> activeIndex;
        private final int index;
        private final String title;

        TabButton(Signal<Integer> activeIndex, int index, String title) {
            this.activeIndex = activeIndex;
            this.index = index;
            this.title = title;
        }

        @Override public boolean isFocusable() { return true; }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            FontSpec font = ctx.theme().fontBody().withWeight(FontSpec.WEIGHT_MEDIUM);
            ShapedText st = ctx.textShaper().shape(title, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
            return new Size(constraints.clampWidth(st.width() + 28f), constraints.clampHeight(32f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            boolean selected = Integer.valueOf(index).equals(activeIndex.get());
            boolean hovered = ctx.isHovered(this);
            boolean focused = ctx.focusManager().isFocused(this);
            Rect b = bounds();
            CornerRadius r = CornerRadius.all(7f);

            if (selected) {
                canvas.drawShadow(b, r, t.shadowSm());
                canvas.fillRoundedRect(b, r, t.surface());
            } else if (hovered) {
                canvas.fillRoundedRect(b, r, t.surface().withAlpha(0.55f));
            }

            if (focused && ctx.focusManager().isKeyboardFocusVisible()) {
                canvas.strokeRoundedRect(b.expand(1.5f), CornerRadius.all(8f), new Stroke(t.focusRing(), 2f));
            }

            FontSpec font = t.fontBody().withWeight(selected ? FontSpec.WEIGHT_SEMIBOLD : FontSpec.WEIGHT_MEDIUM);
            ShapedText st = ctx.textShaper().shape(title, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
            float tx = b.x() + (b.width() - st.width()) * 0.5f;
            float ty = b.y() + (b.height() - st.height()) * 0.5f;
            canvas.drawText(st, tx, ty, selected ? t.primary() : t.textSecondary());
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            switch (event) {
                case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                    activeIndex.set(index);
                    return true;
                }
                case InputEvent.KeyDown k when (k.key() == KeyCode.ENTER || k.key() == KeyCode.SPACE) -> {
                    activeIndex.set(index);
                    return true;
                }
                default -> {
                    return false;
                }
            }
        }

        @Override public A11yRole a11yRole() { return A11yRole.TAB; }
        @Override public String a11yName() { return title; }
        @Override public A11yState a11yState(UiContext ctx) {
            return super.a11yState(ctx).withSelected(Integer.valueOf(index).equals(activeIndex.peek()));
        }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT, A11yAction.FOCUS); }
    }
}
