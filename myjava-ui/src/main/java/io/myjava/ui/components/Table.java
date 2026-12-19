package io.myjava.ui.components;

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
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Native GPU Data Table supporting column header sorting, row selection, zebra striping, and mouse wheel scroll.
 */
public final class Table<T> extends UiNode {
    public record Column<T>(String title, float weight, Function<T, String> extractor) {}

    private static final float HEADER_H = 38f;
    private static final float ROW_H = 36f;

    private final List<Column<T>> columns;
    private final List<T> rows;
    private final Signal<Integer> selectedRow;
    private int sortCol = -1;
    private boolean sortAsc = true;
    private float scrollY = 0f;

    public Table(List<Column<T>> columns, List<T> rows, Signal<Integer> selectedRow) {
        this.columns = List.copyOf(columns);
        this.rows = new ArrayList<>(rows);
        this.selectedRow = selectedRow;
        layout.width = Length.FILL;
        layout.height = Length.px(220f);
    }

    @Override public Table<T> id(String testId) { super.id(testId); return this; }
    @Override public Table<T> height(float px) { super.height(px); return this; }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 480f);
        float h = layout.resolveHeight(constraints.maxHeight(), 220f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        CornerRadius r = t.radiusMd();
        canvas.fillRoundedRect(b, r, t.surface());
        canvas.strokeRoundedRect(b, r, new Stroke(t.border(), 1f));

        float totalW = 0f;
        for (Column<T> col : columns) totalW += Math.max(0.2f, col.weight());

        // Header background
        Rect headerR = new Rect(b.x() + 1f, b.y() + 1f, b.width() - 2f, HEADER_H);
        canvas.fillRoundedRect(headerR, CornerRadius.top(r.uniformOrMax() - 1f), t.surfaceMuted());
        canvas.drawLine(b.x(), b.y() + HEADER_H, b.right(), b.y() + HEADER_H, new Stroke(t.border(), 1f));

        float cx = b.x();
        FontSpec hFont = t.fontSmall().withWeight(FontSpec.WEIGHT_BOLD);
        for (int c = 0; c < columns.size(); c++) {
            Column<T> col = columns.get(c);
            float cw = b.width() * (Math.max(0.2f, col.weight()) / totalW);
            String label = col.title() + (sortCol == c ? (sortAsc ? " ^" : " v") : "");
            ShapedText st = ctx.textShaper().shape(label, hFont, Math.max(1f, cw - 20f), TextAlign.LEFT);
            canvas.drawText(st, cx + 12f, headerR.centerY() - st.height() * 0.5f,
                    sortCol == c ? t.primary() : t.textSecondary());
            cx += cw;
        }

        // Rows viewport
        Rect bodyR = new Rect(b.x() + 1f, b.y() + HEADER_H + 1f, b.width() - 2f, Math.max(1f, b.height() - HEADER_H - 2f));
        float maxScroll = Math.max(0f, rows.size() * ROW_H - bodyR.height());
        scrollY = Math.clamp(scrollY, 0f, maxScroll);

        canvas.save();
        canvas.clipRect(bodyR);
        Integer selObj = selectedRow.get();
        int sel = selObj == null ? -1 : selObj;

        int first = Math.max(0, (int) Math.floor(scrollY / ROW_H));
        int last = Math.min(rows.size() - 1, (int) Math.ceil((scrollY + bodyR.height()) / ROW_H));
        for (int i = first; i <= last; i++) {
            float ry = bodyR.y() + i * ROW_H - scrollY;
            Rect rowR = new Rect(bodyR.x(), ry, bodyR.width(), ROW_H);
            boolean isSel = (i == sel);
            if (isSel) {
                canvas.fillRect(rowR, t.primarySoft());
            } else if (i % 2 == 1) {
                canvas.fillRect(rowR, t.surfaceMuted().withAlpha(0.35f));
            }
            canvas.drawLine(rowR.x(), rowR.bottom(), rowR.right(), rowR.bottom(), new Stroke(t.border().withAlpha(0.6f), 1f));

            float rx = b.x();
            T item = rows.get(i);
            for (Column<T> col : columns) {
                float cw = b.width() * (Math.max(0.2f, col.weight()) / totalW);
                String val = col.extractor().apply(item);
                ShapedText st = ctx.textShaper().shape(val, t.fontSmall(), Math.max(1f, cw - 20f), TextAlign.LEFT);
                canvas.drawText(st, rx + 12f, rowR.centerY() - st.height() * 0.5f,
                        isSel ? t.primary() : t.textPrimary());
                rx += cw;
            }
        }
        canvas.restore();
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        Rect b = bounds();
        if (event instanceof InputEvent.MouseWheel w) {
            float bodyH = Math.max(1f, b.height() - HEADER_H - 2f);
            float maxScroll = Math.max(0f, rows.size() * ROW_H - bodyH);
            if (maxScroll <= 0f) return false;
            scrollY = Math.clamp(scrollY + w.deltaY(), 0f, maxScroll);
            return true;
        }
        if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && b.contains(m.x(), m.y())) {
            if (m.y() < b.y() + HEADER_H) {
                // Sort by clicked column
                float totalW = 0f;
                for (Column<T> col : columns) totalW += Math.max(0.2f, col.weight());
                float cx = b.x();
                for (int c = 0; c < columns.size(); c++) {
                    float cw = b.width() * (Math.max(0.2f, columns.get(c).weight()) / totalW);
                    if (m.x() >= cx && m.x() < cx + cw) {
                        if (sortCol == c) sortAsc = !sortAsc;
                        else { sortCol = c; sortAsc = true; }
                        Function<T, String> ext = columns.get(c).extractor();
                        Comparator<T> cmp = Comparator.comparing(ext, String.CASE_INSENSITIVE_ORDER);
                        rows.sort(sortAsc ? cmp : cmp.reversed());
                        return true;
                    }
                    cx += cw;
                }
            } else {
                int idx = (int) Math.floor((m.y() - (b.y() + HEADER_H) + scrollY) / ROW_H);
                if (idx >= 0 && idx < rows.size()) {
                    selectedRow.set(idx);
                    return true;
                }
            }
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.LIST; }
    @Override public String a11yName() { return "Data Table"; }
}
