package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
import io.myjava.gfx.canvas.Canvas;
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
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Expandable / collapsible Accordion disclosure section.
 */
public final class Accordion extends FlexBox {
    private final Signal<Boolean> expanded;
    private final UiNode body;

    public Accordion(String title, UiNode content, boolean initiallyExpanded) {
        super(FlexDirection.COLUMN);
        this.expanded = Signal.of(initiallyExpanded);
        widthFill();
        radius(10f);
        background(Theme::surface);
        border(Theme::border, 1f);
        clip(true);

        addChildInternal(new AccordionHeader(title, expanded));
        this.body = new FlexBox(FlexDirection.COLUMN)
                .widthFill()
                .padding(12, 16)
                .child(content);
        addChildInternal(new Dynamic<>(expanded::get, open -> open
                ? new FlexBox(FlexDirection.COLUMN).widthFill().children(new Divider(false), body)
                : new Spacer(0f)));
    }

    public Signal<Boolean> expandedSignal() { return expanded; }
    @Override public Accordion id(String testId) { super.id(testId); return this; }

    private static final class AccordionHeader extends UiNode {
        private final String title;
        private final Signal<Boolean> expanded;

        AccordionHeader(String title, Signal<Boolean> expanded) {
            this.title = title;
            this.expanded = expanded;
            layout.width = Length.FILL;
        }

        @Override public boolean isFocusable() { return true; }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 280f;
            return new Size(constraints.clampWidth(w), constraints.clampHeight(42f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            Rect b = bounds();
            if (ctx.isHovered(this)) {
                canvas.fillRect(b, t.surfaceMuted().withAlpha(0.6f));
            }
            ShapedText st = ctx.textShaper().shape(title, t.fontBody().withWeight(FontSpec.WEIGHT_SEMIBOLD),
                    Math.max(1f, b.width() - 48f), TextAlign.LEFT);
            canvas.drawText(st, b.x() + 16f, b.centerY() - st.height() * 0.5f, t.textPrimary());

            boolean open = Boolean.TRUE.equals(expanded.get());
            Icon.drawIcon(canvas, open ? Icon.Kind.CHEVRON_DOWN : Icon.Kind.CHEVRON_RIGHT,
                    new Rect(b.right() - 28f, b.centerY() - 7f, 14f, 14f), t.textMuted());
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
                expanded.set(!Boolean.TRUE.equals(expanded.peek()));
                return true;
            }
            return false;
        }

        @Override public A11yRole a11yRole() { return A11yRole.BUTTON; }
        @Override public String a11yName() { return title; }
        @Override public A11yState a11yState(UiContext ctx) { return super.a11yState(ctx).withExpanded(Boolean.TRUE.equals(expanded.peek())); }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK); }
    }
}
