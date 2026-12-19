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
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.Set;
import java.util.function.Consumer;

/**
 * Native single-line text input with caret positioning, selection, clipboard Cut/Copy/Paste,
 * password masking, and OS IME composition anchor synchronization.
 */
public final class TextInput extends UiNode {
    private final Signal<String> value;
    private String placeholder = "";
    private String ariaLabel = "Text input";
    private boolean password = false;
    private Consumer<String> onSubmit;

    private int caret = 0;
    private int selectionAnchor = 0;
    private float scrollX = 0f;
    private ShapedText lastShaped;

    public TextInput(Signal<String> value) {
        this.value = value;
        this.caret = safeText().length();
        this.selectionAnchor = this.caret;
        layout.width = Length.FILL;
    }

    public TextInput placeholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        if ("Text input".equals(this.ariaLabel) && !this.placeholder.isEmpty()) {
            this.ariaLabel = this.placeholder;
        }
        return this;
    }

    public TextInput label(String label) { this.ariaLabel = label; return this; }
    public TextInput password(boolean pwd) { this.password = pwd; return this; }
    public TextInput onSubmit(Consumer<String> handler) { this.onSubmit = handler; return this; }

    @Override public TextInput id(String testId) { super.id(testId); return this; }
    @Override public TextInput width(float px) { super.width(px); return this; }
    @Override public TextInput disabled(boolean d) { super.disabled(d); return this; }

    @Override public boolean isFocusable() { return !isDisabled(); }
    @Override public CursorType cursor() { return isDisabled() ? CursorType.NOT_ALLOWED : CursorType.TEXT; }

    private String safeText() {
        String s = value.get();
        return s == null ? "" : s;
    }

    private String displayText(String raw) {
        return password ? "\u2022".repeat(raw.length()) : raw;
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 240f);
        float h = layout.resolveHeight(constraints.maxHeight(), 38f);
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
        Color borderColor = focused ? t.primary() : (hovered ? t.borderStrong() : t.border());
        canvas.strokeRoundedRect(b, r, new Stroke(borderColor, focused ? 1.75f : 1f));
        if (focused) {
            canvas.strokeRoundedRect(b.expand(2f), CornerRadius.all(r.uniformOrMax() + 2f), new Stroke(t.focusRing(), 2f));
        }

        String raw = safeText();
        clampCaret(raw.length());
        String shown = displayText(raw);
        FontSpec font = t.fontBody();

        Rect inner = new Rect(b.x() + 12f, b.y() + 4f, Math.max(1f, b.width() - 24f), Math.max(1f, b.height() - 8f));
        canvas.save();
        canvas.clipRect(inner);

        if (shown.isEmpty()) {
            this.lastShaped = ctx.textShaper().shape("", font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
            if (!placeholder.isEmpty()) {
                ShapedText ph = ctx.textShaper().shape(placeholder, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
                float ty = inner.y() + (inner.height() - ph.height()) * 0.5f;
                canvas.drawText(ph, inner.x(), ty, t.textMuted());
            }
            if (focused) {
                float cy = inner.y() + (inner.height() - 18f) * 0.5f;
                canvas.fillRect(new Rect(inner.x(), cy, 1.75f, 18f), t.primary());
                ctx.setImePosition(inner.x(), cy + 18f);
            }
        } else {
            ShapedText st = ctx.textShaper().shape(shown, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
            this.lastShaped = st;
            float caretX = st.caretXForIndex(caret);
            if (caretX - scrollX > inner.width() - 4f) {
                scrollX = caretX - inner.width() + 8f;
            } else if (caretX - scrollX < 0f) {
                scrollX = Math.max(0f, caretX - 8f);
            }
            float tx = inner.x() - scrollX;
            float ty = inner.y() + (inner.height() - st.height()) * 0.5f;

            // Selection highlight
            if (focused && selectionAnchor != caret) {
                int s0 = Math.min(selectionAnchor, caret);
                int s1 = Math.max(selectionAnchor, caret);
                float sx0 = tx + st.caretXForIndex(s0);
                float sx1 = tx + st.caretXForIndex(s1);
                canvas.fillRoundedRect(new Rect(sx0, ty, Math.max(2f, sx1 - sx0), st.height()),
                        CornerRadius.all(3f), t.selectionBg());
            }

            canvas.drawText(st, tx, ty, isDisabled() ? t.textMuted() : t.textPrimary());

            if (focused) {
                float cx = tx + caretX;
                float cy = inner.y() + (inner.height() - 18f) * 0.5f;
                canvas.fillRect(new Rect(cx, cy, 1.75f, 18f), t.primary());
                ctx.setImePosition(cx, cy + 18f);
            }
        }
        canvas.restore();
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (isDisabled()) return false;
        String raw = safeText();
        clampCaret(raw.length());

        switch (event) {
            case InputEvent.MouseDown m when m.button() == MouseButton.LEFT -> {
                if (m.clickCount() >= 2) {
                    selectionAnchor = 0;
                    caret = raw.length();
                } else {
                    float localX = m.x() - (bounds().x() + 12f) + scrollX;
                    int idx = lastShaped != null ? lastShaped.hitTestPoint(localX, 0f) : raw.length();
                    caret = Math.clamp(idx, 0, raw.length());
                    if (!m.modifiers().shift()) {
                        selectionAnchor = caret;
                    }
                }
                return true;
            }
            case InputEvent.MouseMove m when ctx.isActive(this) -> {
                float localX = m.x() - (bounds().x() + 12f) + scrollX;
                int idx = lastShaped != null ? lastShaped.hitTestPoint(localX, 0f) : raw.length();
                caret = Math.clamp(idx, 0, raw.length());
                return true;
            }
            case InputEvent.CharInput ch -> {
                String clean = ch.text().replace("\r", "").replace("\n", "");
                if (!clean.isEmpty()) {
                    replaceSelection(raw, clean);
                }
                return true;
            }
            case InputEvent.KeyDown k -> {
                boolean ctrl = k.modifiers().ctrl();
                boolean shift = k.modifiers().shift();
                switch (k.key()) {
                    case A -> {
                        if (ctrl) { selectionAnchor = 0; caret = raw.length(); return true; }
                    }
                    case C -> {
                        if (ctrl && !password && selectionAnchor != caret) {
                            ctx.clipboard().setText(selectedText(raw));
                            return true;
                        }
                    }
                    case X -> {
                        if (ctrl && !password && selectionAnchor != caret) {
                            ctx.clipboard().setText(selectedText(raw));
                            replaceSelection(raw, "");
                            return true;
                        }
                    }
                    case V -> {
                        if (ctrl) {
                            String clip = ctx.clipboard().getText();
                            if (clip != null && !clip.isEmpty()) {
                                replaceSelection(raw, clip.replace("\r", "").replace("\n", " "));
                            }
                            return true;
                        }
                    }
                    case LEFT -> {
                        if (caret > 0) caret--;
                        if (!shift) selectionAnchor = caret;
                        return true;
                    }
                    case RIGHT -> {
                        if (caret < raw.length()) caret++;
                        if (!shift) selectionAnchor = caret;
                        return true;
                    }
                    case HOME -> {
                        caret = 0;
                        if (!shift) selectionAnchor = caret;
                        return true;
                    }
                    case END -> {
                        caret = raw.length();
                        if (!shift) selectionAnchor = caret;
                        return true;
                    }
                    case BACKSPACE -> {
                        if (selectionAnchor != caret) {
                            replaceSelection(raw, "");
                        } else if (caret > 0) {
                            String next = raw.substring(0, caret - 1) + raw.substring(caret);
                            caret--;
                            selectionAnchor = caret;
                            value.set(next);
                        }
                        return true;
                    }
                    case DELETE -> {
                        if (selectionAnchor != caret) {
                            replaceSelection(raw, "");
                        } else if (caret < raw.length()) {
                            String next = raw.substring(0, caret) + raw.substring(caret + 1);
                            value.set(next);
                        }
                        return true;
                    }
                    case ENTER -> {
                        if (onSubmit != null) onSubmit.accept(raw);
                        return true;
                    }
                    default -> {}
                }
            }
            default -> {}
        }
        return false;
    }

    private String selectedText(String raw) {
        int s0 = Math.min(selectionAnchor, caret);
        int s1 = Math.max(selectionAnchor, caret);
        return raw.substring(s0, s1);
    }

    private void replaceSelection(String raw, String insertion) {
        int s0 = Math.min(selectionAnchor, caret);
        int s1 = Math.max(selectionAnchor, caret);
        String next = raw.substring(0, s0) + insertion + raw.substring(s1);
        caret = s0 + insertion.length();
        selectionAnchor = caret;
        value.set(next);
    }

    private void clampCaret(int len) {
        caret = Math.clamp(caret, 0, len);
        selectionAnchor = Math.clamp(selectionAnchor, 0, len);
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT_INPUT; }
    @Override public String a11yName() { return ariaLabel; }
    @Override public String a11yValue() { return password ? "*".repeat(safeText().length()) : safeText(); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.FOCUS, A11yAction.SET_VALUE); }
}
