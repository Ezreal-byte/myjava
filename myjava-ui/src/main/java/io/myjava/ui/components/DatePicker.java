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
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;

/**
 * Interactive calendar DatePicker bound to {@link Signal}{@code <LocalDate>} with month navigation.
 */
public final class DatePicker extends UiNode {
    private static final float HEADER_H = 34f;
    private static final float DOW_H = 24f;
    private static final float CELL_H = 30f;
    private static final String[] DOW = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};

    private final Signal<LocalDate> date;
    private YearMonth viewingMonth;

    public DatePicker(Signal<LocalDate> date) {
        this.date = date;
        LocalDate init = date.peek() != null ? date.peek() : LocalDate.now();
        this.viewingMonth = YearMonth.from(init);
        width(256f);
    }

    @Override public DatePicker id(String testId) { super.id(testId); return this; }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(), 256f);
        float h = HEADER_H + DOW_H + 6 * CELL_H + 20f;
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        canvas.fillRoundedRect(b, r, t.surface());
        canvas.strokeRoundedRect(b, r, new Stroke(t.border(), 1f));

        float pad = 10f;
        float innerW = b.width() - pad * 2f;
        float cellW = innerW / 7f;

        // Month navigation header
        Rect prevR = new Rect(b.x() + pad, b.y() + pad, 28f, 26f);
        Rect nextR = new Rect(b.right() - pad - 28f, b.y() + pad, 28f, 26f);
        canvas.fillRoundedRect(prevR, CornerRadius.all(6f), t.surfaceMuted());
        canvas.fillRoundedRect(nextR, CornerRadius.all(6f), t.surfaceMuted());
        Icon.drawIcon(canvas, Icon.Kind.CHEVRON_LEFT, new Rect(prevR.centerX() - 6f, prevR.centerY() - 6f, 12f, 12f), t.textPrimary());
        Icon.drawIcon(canvas, Icon.Kind.CHEVRON_RIGHT, new Rect(nextR.centerX() - 6f, nextR.centerY() - 6f, 12f, 12f), t.textPrimary());

        String ymLabel = viewingMonth.getYear() + "-" + String.format("%02d", viewingMonth.getMonthValue());
        ShapedText hTxt = ctx.textShaper().shape(ymLabel, t.fontBody().withWeight(FontSpec.WEIGHT_SEMIBOLD), Float.POSITIVE_INFINITY, TextAlign.CENTER);
        canvas.drawText(hTxt, b.centerX() - hTxt.width() * 0.5f, b.y() + pad + (26f - hTxt.height()) * 0.5f, t.textPrimary());

        // Day-of-week header
        float dowY = b.y() + pad + HEADER_H;
        for (int i = 0; i < 7; i++) {
            ShapedText d = ctx.textShaper().shape(DOW[i], t.fontSmall().withWeight(FontSpec.WEIGHT_SEMIBOLD), Float.POSITIVE_INFINITY, TextAlign.CENTER);
            float cx = b.x() + pad + i * cellW + (cellW - d.width()) * 0.5f;
            canvas.drawText(d, cx, dowY, t.textMuted());
        }

        // Day cells
        LocalDate sel = date.get();
        int firstDow = viewingMonth.atDay(1).getDayOfWeek().getValue() - 1; // 0 = Mon
        int days = viewingMonth.lengthOfMonth();
        float gridY = dowY + DOW_H;

        for (int day = 1; day <= days; day++) {
            int slot = firstDow + (day - 1);
            int row = slot / 7;
            int col = slot % 7;
            Rect cell = new Rect(b.x() + pad + col * cellW + 2f, gridY + row * CELL_H + 2f, cellW - 4f, CELL_H - 4f);
            LocalDate cur = viewingMonth.atDay(day);
            boolean isSel = cur.equals(sel);
            if (isSel) {
                canvas.fillRoundedRect(cell, CornerRadius.all(7f), t.primary());
            }
            ShapedText dt = ctx.textShaper().shape(String.valueOf(day), t.fontSmall().withWeight(isSel ? FontSpec.WEIGHT_BOLD : FontSpec.WEIGHT_REGULAR),
                    Float.POSITIVE_INFINITY, TextAlign.CENTER);
            canvas.drawText(dt, cell.centerX() - dt.width() * 0.5f, cell.centerY() - dt.height() * 0.5f,
                    isSel ? t.textOnPrimary() : t.textPrimary());
        }
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (!(event instanceof InputEvent.MouseUp m) || m.button() != MouseButton.LEFT || !bounds().contains(m.x(), m.y())) {
            return false;
        }
        Rect b = bounds();
        float pad = 10f;
        Rect prevR = new Rect(b.x() + pad, b.y() + pad, 28f, 26f);
        Rect nextR = new Rect(b.right() - pad - 28f, b.y() + pad, 28f, 26f);
        if (prevR.contains(m.x(), m.y())) {
            viewingMonth = viewingMonth.minusMonths(1);
            return true;
        }
        if (nextR.contains(m.x(), m.y())) {
            viewingMonth = viewingMonth.plusMonths(1);
            return true;
        }
        float gridY = b.y() + pad + HEADER_H + DOW_H;
        if (m.y() >= gridY) {
            float cellW = (b.width() - pad * 2f) / 7f;
            int col = Math.clamp((int) Math.floor((m.x() - (b.x() + pad)) / cellW), 0, 6);
            int row = (int) Math.floor((m.y() - gridY) / CELL_H);
            int firstDow = viewingMonth.atDay(1).getDayOfWeek().getValue() - 1;
            int day = row * 7 + col - firstDow + 1;
            if (day >= 1 && day <= viewingMonth.lengthOfMonth()) {
                date.set(viewingMonth.atDay(day));
                return true;
            }
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.GROUP; }
    @Override public String a11yName() { return "Date Picker"; }
    @Override public String a11yValue() { LocalDate d = date.peek(); return d == null ? "" : d.toString(); }
    @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT); }
}
