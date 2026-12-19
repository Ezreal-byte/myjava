package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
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
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Removable Tag chip with optional close action.
 */
public final class Tag extends UiNode {
    private final String label;
    private Runnable onClose;
    private boolean dismissed = false;

    public Tag(String label) {
        this.label = label == null ? "" : label;
    }

    public Tag onClose(Runnable onClose) { this.onClose = onClose; return this; }
    @Override public Tag id(String testId) { super.id(testId); return this; }

    @Override public boolean isVisible() { return super.isVisible() && !dismissed; }
    @Override public CursorType cursor() { return onClose != null ? CursorType.POINTER : CursorType.DEFAULT; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        if (!isVisible()) return Size.ZERO;
        FontSpec f = ctx.theme().fontSmall().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(label, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float closeExtra = onClose != null ? 18f : 0f;
        return new Size(constraints.clampWidth(st.width() + 20f + closeExtra), constraints.clampHeight(26f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (!isVisible()) return;
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = CornerRadius.all(7f);
        canvas.fillRoundedRect(b, r, t.surfaceMuted());
        canvas.strokeRoundedRect(b, r, new Stroke(ctx.isHovered(this) && onClose != null ? t.borderStrong() : t.border(), 1f));

        FontSpec f = t.fontSmall().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(label, f, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        canvas.drawText(st, b.x() + 10f, b.y() + (b.height() - st.height()) * 0.5f, t.textPrimary());

        if (onClose != null) {
            Rect xBox = new Rect(b.right() - 20f, b.centerY() - 6f, 12f, 12f);
            Icon.drawIcon(canvas, Icon.Kind.CLOSE, xBox, t.textMuted());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (onClose != null && event instanceof InputEvent.MouseUp m
                && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
            dismissed = true;
            onClose.run();
            return true;
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.BADGE; }
    @Override public String a11yName() { return label; }
    @Override public Set<A11yAction> a11yActions() { return onClose != null ? Set.of(A11yAction.CLICK) : Set.of(); }
}
