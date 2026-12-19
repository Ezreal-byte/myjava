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
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Interactive color swatch palette bound to {@link Signal}{@code <Color>}.
 */
public final class ColorPicker extends UiNode {
    public static final List<Color> DEFAULT_SWATCHES = List.of(
            Color.hex("#E11D48"), Color.hex("#4F46E5"), Color.hex("#2563EB"),
            Color.hex("#059669"), Color.hex("#D97706"), Color.hex("#7C3AED"),
            Color.hex("#0EA5E9"), Color.hex("#EC4899"), Color.hex("#0F172A")
    );

    private static final float SWATCH_SIZE = 28f;
    private static final float GAP = 8f;

    private final Signal<Color> selected;
    private final List<Color> swatches;
    private Consumer<Color> onChange;

    public ColorPicker(Signal<Color> selected) {
        this(selected, DEFAULT_SWATCHES);
    }

    public ColorPicker(Signal<Color> selected, List<Color> swatches) {
        this.selected = selected;
        this.swatches = List.copyOf(swatches);
    }

    public ColorPicker onChange(Consumer<Color> handler) { this.onChange = handler; return this; }
    @Override public ColorPicker id(String testId) { super.id(testId); return this; }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = swatches.size() * SWATCH_SIZE + Math.max(0, swatches.size() - 1) * GAP;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(SWATCH_SIZE + 6f));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Rect b = bounds();
        Color cur = selected.get();
        for (int i = 0; i < swatches.size(); i++) {
            Color c = swatches.get(i);
            float sx = b.x() + i * (SWATCH_SIZE + GAP);
            Rect r = new Rect(sx, b.y() + 3f, SWATCH_SIZE, SWATCH_SIZE);
            boolean isSel = c.equals(cur);
            if (isSel) {
                canvas.strokeRoundedRect(r.expand(2.5f), CornerRadius.all(10f), new Stroke(c, 2.2f));
            }
            canvas.fillRoundedRect(r, CornerRadius.all(8f), c);
            if (isSel) {
                Icon.drawIcon(canvas, Icon.Kind.CHECK, new Rect(r.centerX() - 6f, r.centerY() - 6f, 12f, 12f), Color.WHITE);
            }
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
            int idx = (int) Math.floor((m.x() - bounds().x()) / (SWATCH_SIZE + GAP));
            if (idx >= 0 && idx < swatches.size()) {
                Color chosen = swatches.get(idx);
                selected.set(chosen);
                if (onChange != null) onChange.accept(chosen);
                return true;
            }
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.RADIO_GROUP; }
    @Override public String a11yName() { return "Color Picker"; }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT); }
}
