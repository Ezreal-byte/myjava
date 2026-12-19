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
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Interactive filterable Chip bound to a {@link Signal}{@code <Boolean>}.
 */
public final class Chip extends UiNode {
    private final String label;
    private final Signal<Boolean> selected;

    public Chip(String label, Signal<Boolean> selected) {
        this.label = label == null ? "" : label;
        this.selected = selected;
    }

    @Override public Chip id(String testId) { super.id(testId); return this; }
    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        FontSpec f = ctx.theme().fontSmall().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(label, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        boolean sel = Boolean.TRUE.equals(selected.get());
        return new Size(constraints.clampWidth(st.width() + (sel ? 38f : 24f)), constraints.clampHeight(30f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        boolean sel = Boolean.TRUE.equals(selected.get());
        boolean hovered = ctx.isHovered(this);
        Rect b = bounds();
        CornerRadius pill = CornerRadius.all(b.height() * 0.5f);

        canvas.fillRoundedRect(b, pill, sel ? t.primarySoft() : (hovered ? t.surfaceMuted() : t.surface()));
        canvas.strokeRoundedRect(b, pill, new Stroke(sel ? t.primary() : (hovered ? t.borderStrong() : t.border()), sel ? 1.4f : 1f));

        float tx = b.x() + 12f;
        if (sel) {
            Icon.drawIcon(canvas, Icon.Kind.CHECK, new Rect(b.x() + 9f, b.centerY() - 6f, 12f, 12f), t.primary());
            tx += 14f;
        }
        FontSpec f = t.fontSmall().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(label, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        canvas.drawText(st, tx, b.y() + (b.height() - st.height()) * 0.5f, sel ? t.primary() : t.textPrimary());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                selected.set(!Boolean.TRUE.equals(selected.peek()));
                return true;
            }
            case InputEvent.KeyDown k when (k.key() == KeyCode.SPACE || k.key() == KeyCode.ENTER) -> {
                selected.set(!Boolean.TRUE.equals(selected.peek()));
                return true;
            }
            default -> { return false; }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.CHECKBOX; }
    @Override public String a11yName() { return label; }
    @Override public A11yState a11yState(UiContext ctx) { return super.a11yState(ctx).withSelected(Boolean.TRUE.equals(selected.peek())); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
}
