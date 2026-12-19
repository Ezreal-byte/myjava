package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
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
import io.myjava.ui.theme.Theme;

import java.util.Set;
import java.util.function.Supplier;

public final class Button extends UiNode {
    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Supplier<String> labelSupplier;
    private Variant variant = Variant.SECONDARY;
    private Runnable onClick;
    private String lastLabel = "";
    private float padH = 16f;
    private float padV = 9f;

    public Button(String label) {
        this(() -> label);
    }

    public Button(Supplier<String> labelSupplier) {
        this.labelSupplier = labelSupplier;
    }

    public Button variant(Variant v) { this.variant = v; return this; }
    public Button primary()   { return variant(Variant.PRIMARY); }
    public Button secondary() { return variant(Variant.SECONDARY); }
    public Button ghost()     { return variant(Variant.GHOST); }
    public Button danger()    { return variant(Variant.DANGER); }
    public Button compact()   { this.padH = 12f; this.padV = 6f; return this; }
    public Button onClick(Runnable handler) { this.onClick = handler; return this; }

    @Override public Button id(String testId) { super.id(testId); return this; }
    @Override public Button disabled(boolean d) { super.disabled(d); return this; }
    @Override public Button width(float px) { super.width(px); return this; }
    @Override public Button widthFill() { super.widthFill(); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        lastLabel = labelSupplier.get();
        if (lastLabel == null) lastLabel = "";
        FontSpec font = ctx.theme().fontBody().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(lastLabel, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float w = layout.resolveWidth(constraints.maxWidth(), st.width() + padH * 2f);
        float h = layout.resolveHeight(constraints.maxHeight(), Math.max(36f, st.height() + padV * 2f));
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        lastLabel = labelSupplier.get();
        if (lastLabel == null) lastLabel = "";

        boolean hovered = !isDisabled() && ctx.isHovered(this);
        boolean pressed = !isDisabled() && ctx.isActive(this);
        boolean focused = ctx.focusManager().isFocused(this);
        Rect b = bounds();
        CornerRadius r = t.radiusMd();

        if (isDisabled()) {
            canvas.pushOpacity(0.50f);
        }

        switch (variant) {
            case PRIMARY -> {
                if (!pressed) {
                    canvas.drawShadow(b, r, t.shadowSm());
                }
                if (pressed) {
                    canvas.fillRoundedRect(b, r, t.primaryActive());
                } else if (hovered) {
                    canvas.fillRoundedRect(b, r, t.primaryHover());
                } else {
                    canvas.fillRoundedRectGradient(b, r, LinearGradient.vertical(t.primary().lighten(0.06f), t.primary()));
                }
            }
            case SECONDARY -> {
                Color bg = pressed ? t.surfaceMuted() : (hovered ? t.surfaceMuted().lerp(t.surface(), 0.4f) : t.surface());
                if (!pressed) canvas.drawShadow(b, r, t.shadowSm());
                canvas.fillRoundedRect(b, r, bg);
                canvas.strokeRoundedRect(b, r, new Stroke(hovered ? t.borderStrong() : t.border(), 1f));
            }
            case GHOST -> {
                if (pressed) {
                    canvas.fillRoundedRect(b, r, t.surfaceMuted());
                } else if (hovered) {
                    canvas.fillRoundedRect(b, r, t.surfaceMuted().withAlpha(0.75f));
                }
            }
            case DANGER -> {
                Color bg = pressed ? t.danger().darken(0.15f) : (hovered ? t.dangerHover() : t.danger());
                if (!pressed) canvas.drawShadow(b, r, t.shadowSm());
                canvas.fillRoundedRect(b, r, bg);
            }
        }

        if (focused && ctx.focusManager().isKeyboardFocusVisible()) {
            canvas.strokeRoundedRect(b.expand(2.5f), CornerRadius.all(r.uniformOrMax() + 2f), new Stroke(t.focusRing(), 2.5f));
        }

        Color fg = switch (variant) {
            case PRIMARY, DANGER -> t.textOnPrimary();
            case SECONDARY, GHOST -> t.textPrimary();
        };

        FontSpec font = t.fontBody().withWeight(FontSpec.WEIGHT_MEDIUM);
        ShapedText st = ctx.textShaper().shape(lastLabel, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        float tx = b.x() + (b.width() - st.width()) * 0.5f;
        float ty = b.y() + (b.height() - st.height()) * 0.5f;
        canvas.drawText(st, tx, ty, fg);

        if (isDisabled()) {
            canvas.popOpacity();
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> {
                return true;
            }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT -> {
                if (bounds().contains(m.x(), m.y())) {
                    triggerClick();
                }
                return true;
            }
            case InputEvent.KeyDown k when (k.key() == KeyCode.ENTER || k.key() == KeyCode.SPACE) -> {
                triggerClick();
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void triggerClick() {
        if (onClick != null) {
            onClick.run();
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.BUTTON; }
    @Override public String a11yName() { return lastLabel; }
    @Override public Set<A11yAction> a11yActions() { return isDisabled() ? Set.of() : Set.of(A11yAction.CLICK, A11yAction.FOCUS); }
}
