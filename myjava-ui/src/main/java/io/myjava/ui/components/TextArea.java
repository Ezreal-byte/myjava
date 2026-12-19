package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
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

import java.util.Set;

/**
 * Multi-line editable text area with wrapping, newline insertion, clipboard support, and IME anchor.
 */
public final class TextArea extends UiNode {
    private final Signal<String> value;
    private String placeholder = "";
    private String ariaLabel = "Text area";
    private int caret = 0;
    private ShapedText lastShaped;

    public TextArea(Signal<String> value) {
        this.value = value;
        this.caret = safeText().length();
        layout.width = Length.FILL;
        layout.height = Length.px(96f);
    }

    public TextArea placeholder(String p) { this.placeholder = p == null ? "" : p; return this; }
    public TextArea label(String l) { this.ariaLabel = l; return this; }
    @Override public TextArea id(String testId) { super.id(testId); return this; }
    @Override public TextArea height(float px) { super.height(px); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.TEXT; }

    private String safeText() {
        String s = value.get();
        return s == null ? "" : s;
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 280f);
        float h = layout.resolveHeight(constraints.maxHeight(), 96f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        boolean focused = ctx.focusManager().isFocused(this);
        boolean hovered = ctx.isHovered(this);

        canvas.fillRoundedRect(b, r, isDisabled() ? t.surfaceMuted() : t.surface());
        Color border = focused ? t.primary() : (hovered ? t.borderStrong() : t.border());
        canvas.strokeRoundedRect(b, r, new Stroke(border, focused ? 1.75f : 1f));
        if (focused) {
            canvas.strokeRoundedRect(b.expand(2f), CornerRadius.all(r.uniformOrMax() + 2f), new Stroke(t.focusRing(), 2f));
        }

        String raw = safeText();
        caret = Math.clamp(caret, 0, raw.length());
        FontSpec font = t.fontBody();
        Rect inner = new Rect(b.x() + 12f, b.y() + 10f, Math.max(1f, b.width() - 24f), Math.max(1f, b.height() - 20f));

        canvas.save();
        canvas.clipRect(inner);
        if (raw.isEmpty()) {
            this.lastShaped = ctx.textShaper().shape("", font, inner.width(), TextAlign.LEFT);
            if (!placeholder.isEmpty()) {
                ShapedText ph = ctx.textShaper().shape(placeholder, font, inner.width(), TextAlign.LEFT);
                canvas.drawText(ph, inner.x(), inner.y(), t.textMuted());
            }
            if (focused) {
                canvas.fillRect(new Rect(inner.x(), inner.y(), 1.75f, 18f), t.primary());
                ctx.setImePosition(inner.x(), inner.y() + 18f);
            }
        } else {
            ShapedText st = ctx.textShaper().shape(raw, font, inner.width(), TextAlign.LEFT);
            this.lastShaped = st;
            canvas.drawText(st, inner.x(), inner.y(), t.textPrimary());
            if (focused) {
                float cx = inner.x() + st.caretXForIndex(caret);
                float cy = inner.y() + st.caretYForIndex(caret);
                canvas.fillRect(new Rect(cx, cy + 1f, 1.75f, Math.max(16f, st.lineHeight() - 2f)), t.primary());
                ctx.setImePosition(cx, cy + st.lineHeight());
            }
        }
        canvas.restore();
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        String raw = safeText();
        caret = Math.clamp(caret, 0, raw.length());

        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> {
                if (lastShaped != null) {
                    float lx = m.x() - (bounds().x() + 12f);
                    float ly = m.y() - (bounds().y() + 10f);
                    caret = Math.clamp(lastShaped.hitTestPoint(lx, ly), 0, raw.length());
                }
                return true;
            }
            case InputEvent.CharInput ch -> {
                String clean = ch.text().replace("\r", "");
                if (!clean.isEmpty()) {
                    String next = raw.substring(0, caret) + clean + raw.substring(caret);
                    caret += clean.length();
                    value.set(next);
                }
                return true;
            }
            case InputEvent.KeyDown k -> {
                switch (k.key()) {
                    case ENTER -> {
                        String next = raw.substring(0, caret) + "\n" + raw.substring(caret);
                        caret++;
                        value.set(next);
                        return true;
                    }
                    case BACKSPACE -> {
                        if (caret > 0) {
                            String next = raw.substring(0, caret - 1) + raw.substring(caret);
                            caret--;
                            value.set(next);
                        }
                        return true;
                    }
                    case DELETE -> {
                        if (caret < raw.length()) {
                            value.set(raw.substring(0, caret) + raw.substring(caret + 1));
                        }
                        return true;
                    }
                    case LEFT -> { if (caret > 0) caret--; return true; }
                    case RIGHT -> { if (caret < raw.length()) caret++; return true; }
                    case HOME -> { caret = 0; return true; }
                    case END -> { caret = raw.length(); return true; }
                    case V -> {
                        if (k.modifiers().ctrl()) {
                            String clip = ctx.clipboard().getText();
                            if (clip != null && !clip.isEmpty()) {
                                String clean = clip.replace("\r", "");
                                String next = raw.substring(0, caret) + clean + raw.substring(caret);
                                caret += clean.length();
                                value.set(next);
                            }
                            return true;
                        }
                    }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT_AREA; }
    @Override public String a11yName() { return ariaLabel; }
    @Override public String a11yValue() { return safeText(); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.FOCUS, A11yAction.SET_VALUE); }
}
