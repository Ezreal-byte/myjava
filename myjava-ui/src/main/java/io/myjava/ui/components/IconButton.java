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
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.Set;

public final class IconButton extends UiNode {
    private final Icon.Kind icon;
    private String ariaLabel;
    private Runnable onClick;
    private float size = 34f;
    private boolean filled = false;

    public IconButton(Icon.Kind icon, String ariaLabel) {
        this.icon = icon;
        this.ariaLabel = ariaLabel == null ? icon.name() : ariaLabel;
    }

    public IconButton onClick(Runnable r) { this.onClick = r; return this; }
    public IconButton buttonSize(float px) { this.size = Math.max(24f, px); return this; }
    public IconButton filled(boolean f) { this.filled = f; return this; }
    @Override public IconButton id(String testId) { super.id(testId); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(size), constraints.clampHeight(size));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = CornerRadius.all(8f);
        boolean hovered = !isDisabled() && ctx.isHovered(this);
        boolean active = !isDisabled() && ctx.isActive(this);

        if (filled) {
            Color bg = active ? t.primaryActive() : (hovered ? t.primaryHover() : t.primary());
            canvas.fillRoundedRect(b, r, bg);
        } else {
            if (active) canvas.fillRoundedRect(b, r, t.border());
            else if (hovered) canvas.fillRoundedRect(b, r, t.surfaceMuted());
            canvas.strokeRoundedRect(b, r, new Stroke(hovered ? t.borderStrong() : t.border(), 1f));
        }

        Rect iconBox = new Rect(b.centerX() - 9f, b.centerY() - 9f, 18f, 18f);
        Icon.drawIcon(canvas, icon, iconBox, filled ? t.textOnPrimary() : t.textPrimary());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> { return true; }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                if (onClick != null) onClick.run();
                return true;
            }
            case InputEvent.KeyDown k when (k.key() == KeyCode.ENTER || k.key() == KeyCode.SPACE) -> {
                if (onClick != null) onClick.run();
                return true;
            }
            default -> { return false; }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.BUTTON; }
    @Override public String a11yName() { return ariaLabel; }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
}
