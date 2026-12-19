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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Interactive expandable/collapsible hierarchical TreeView.
 */
public final class TreeView extends UiNode {
    public record TreeNode(String id, String label, List<TreeNode> children) {
        public static TreeNode leaf(String id, String label) { return new TreeNode(id, label, List.of()); }
        public static TreeNode folder(String id, String label, TreeNode... kids) { return new TreeNode(id, label, List.of(kids)); }
        public boolean isFolder() { return !children.isEmpty(); }
    }

    private record FlatRow(TreeNode node, int depth) {}

    private static final float ROW_H = 32f;
    private final List<TreeNode> roots;
    private final Signal<String> selectedId;
    private final Set<String> expandedIds = new HashSet<>();

    public TreeView(List<TreeNode> roots, Signal<String> selectedId) {
        this.roots = List.copyOf(roots);
        this.selectedId = selectedId;
        for (TreeNode r : roots) expandedIds.add(r.id());
        layout.width = Length.FILL;
        layout.height = Length.px(210f);
    }

    @Override public TreeView id(String testId) { super.id(testId); return this; }
    @Override public TreeView height(float px) { super.height(px); return this; }
    @Override public CursorType cursor() { return CursorType.POINTER; }

    private List<FlatRow> flatten() {
        List<FlatRow> out = new ArrayList<>();
        for (TreeNode r : roots) append(r, 0, out);
        return out;
    }

    private void append(TreeNode n, int depth, List<FlatRow> out) {
        out.add(new FlatRow(n, depth));
        if (n.isFolder() && expandedIds.contains(n.id())) {
            for (TreeNode c : n.children()) append(c, depth + 1, out);
        }
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        float w = layout.resolveWidth(constraints.maxWidth(),
                Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 280f);
        float h = layout.resolveHeight(constraints.maxHeight(), 210f);
        return new Size(constraints.clampWidth(w), constraints.clampHeight(h));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        canvas.fillRoundedRect(b, t.radiusMd(), t.surface());
        canvas.strokeRoundedRect(b, t.radiusMd(), new Stroke(t.border(), 1f));

        Rect inner = new Rect(b.x() + 6f, b.y() + 6f, Math.max(1f, b.width() - 12f), Math.max(1f, b.height() - 12f));
        canvas.save();
        canvas.clipRect(inner);

        String sel = selectedId.get();
        List<FlatRow> rows = flatten();
        for (int i = 0; i < rows.size(); i++) {
            FlatRow fr = rows.get(i);
            float ry = inner.y() + i * ROW_H;
            if (ry > inner.bottom()) break;
            Rect rowR = new Rect(inner.x(), ry, inner.width(), ROW_H - 2f);
            boolean isSel = Objects.equals(sel, fr.node().id());
            if (isSel) {
                canvas.fillRoundedRect(rowR, CornerRadius.all(6f), t.primarySoft());
            }
            float indent = fr.depth() * 18f + 6f;
            if (fr.node().isFolder()) {
                boolean open = expandedIds.contains(fr.node().id());
                Icon.drawIcon(canvas, open ? Icon.Kind.CHEVRON_DOWN : Icon.Kind.CHEVRON_RIGHT,
                        new Rect(rowR.x() + indent, rowR.centerY() - 6f, 12f, 12f), t.textMuted());
                Icon.drawIcon(canvas, Icon.Kind.FOLDER,
                        new Rect(rowR.x() + indent + 16f, rowR.centerY() - 7f, 14f, 14f), t.primary());
            } else {
                Icon.drawIcon(canvas, Icon.Kind.FILE,
                        new Rect(rowR.x() + indent + 16f, rowR.centerY() - 7f, 14f, 14f), t.textMuted());
            }
            ShapedText st = ctx.textShaper().shape(fr.node().label(),
                    t.fontSmall().withWeight(isSel ? FontSpec.WEIGHT_SEMIBOLD : FontSpec.WEIGHT_REGULAR),
                    Math.max(1f, rowR.width() - indent - 42f), TextAlign.LEFT);
            canvas.drawText(st, rowR.x() + indent + 36f, rowR.centerY() - st.height() * 0.5f,
                    isSel ? t.primary() : t.textPrimary());
        }
        canvas.restore();
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
            int idx = (int) Math.floor((m.y() - (bounds().y() + 6f)) / ROW_H);
            List<FlatRow> rows = flatten();
            if (idx >= 0 && idx < rows.size()) {
                TreeNode n = rows.get(idx).node();
                selectedId.set(n.id());
                if (n.isFolder()) {
                    if (!expandedIds.remove(n.id())) expandedIds.add(n.id());
                }
                return true;
            }
        }
        return false;
    }

    @Override public A11yRole a11yRole() { return A11yRole.LIST; }
    @Override public String a11yName() { return "TreeView"; }
    @Override public String a11yValue() { return selectedId.peek(); }
}
