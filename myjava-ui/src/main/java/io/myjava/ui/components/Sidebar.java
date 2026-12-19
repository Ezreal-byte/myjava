package io.myjava.ui.components;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Left-hand grouped UI Component Library navigation Sidebar with active indicator, icons, and count badges.
 */
public final class Sidebar extends FlexBox {
    public record NavItem(String key, String label, Icon.Kind icon, String badge) {}
    public record NavGroup(String title, List<NavItem> items) {}

    public Sidebar(Signal<String> activeKey, List<NavGroup> groups, float sidebarWidth) {
        super(FlexDirection.COLUMN);
        width(sidebarWidth);
        heightFill();
        padding(14, 12);
        gap(14f);
        background(Theme::surface);

        for (NavGroup g : groups) {
            FlexBox grp = new FlexBox(FlexDirection.COLUMN).widthFill().gap(3f);
            if (g.title() != null && !g.title().isEmpty()) {
                grp.child(new FlexBox(FlexDirection.ROW).padding(4, 10)
                        .child(new Text(g.title()).small().bold().muted()));
            }
            for (NavItem item : g.items()) {
                grp.child(new SidebarRow(activeKey, item));
            }
            addChildInternal(grp);
        }
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        super.paint(canvas, ctx);
        Rect b = bounds();
        // Right hairline border separating sidebar from content
        canvas.fillRect(new Rect(b.right() - 1f, b.y(), 1f, b.height()), ctx.theme().border());
    }

    private static final class SidebarRow extends UiNode {
        private final Signal<String> activeKey;
        private final NavItem item;

        SidebarRow(Signal<String> activeKey, NavItem item) {
            this.activeKey = activeKey;
            this.item = item;
            id("nav-" + item.key());
            layout.width = Length.FILL;
        }

        @Override public boolean isFocusable() { return true; }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 200f;
            return new Size(constraints.clampWidth(w), constraints.clampHeight(36f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            boolean selected = Objects.equals(activeKey.get(), item.key());
            boolean hovered = ctx.isHovered(this);
            Rect b = bounds();
            CornerRadius r = CornerRadius.all(8f);

            if (selected) {
                canvas.fillRoundedRect(b, r, t.primarySoft());
                canvas.fillRoundedRect(new Rect(b.x(), b.y() + 7f, 3f, b.height() - 14f),
                        CornerRadius.all(1.5f), t.primary());
            } else if (hovered) {
                canvas.fillRoundedRect(b, r, t.surfaceMuted());
            }

            float tx = b.x() + 12f;
            if (item.icon() != null) {
                Icon.drawIcon(canvas, item.icon(), new Rect(tx, b.centerY() - 7.5f, 15f, 15f),
                        selected ? t.primary() : t.textMuted());
                tx += 23f;
            }

            FontSpec f = t.fontBody().withSize(13.5f).withWeight(selected ? FontSpec.WEIGHT_SEMIBOLD : FontSpec.WEIGHT_MEDIUM);
            ShapedText st = ctx.textShaper().shape(item.label(), f, Math.max(1f, b.right() - tx - 38f), TextAlign.LEFT);
            canvas.drawText(st, tx, b.centerY() - st.height() * 0.5f, selected ? t.primary() : t.textPrimary());

            if (item.badge() != null && !item.badge().isEmpty()) {
                ShapedText bt = ctx.textShaper().shape(item.badge(), t.fontSmall().withSize(11f).withWeight(FontSpec.WEIGHT_SEMIBOLD),
                        34f, TextAlign.CENTER);
                float bw = Math.max(22f, bt.width() + 10f);
                Rect br = new Rect(b.right() - bw - 8f, b.centerY() - 9.5f, bw, 19f);
                canvas.fillRoundedRect(br, CornerRadius.all(9.5f), selected ? t.primary() : t.surfaceMuted());
                canvas.drawText(bt, br.centerX() - bt.width() * 0.5f, br.centerY() - bt.height() * 0.5f,
                        selected ? t.textOnPrimary() : t.textMuted());
            }
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            switch (event) {
                case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y()) -> {
                    activeKey.set(item.key());
                    return true;
                }
                case InputEvent.KeyDown k when (k.key() == KeyCode.ENTER || k.key() == KeyCode.SPACE) -> {
                    activeKey.set(item.key());
                    return true;
                }
                default -> { return false; }
            }
        }

        @Override public A11yRole a11yRole() { return A11yRole.TAB; }
        @Override public String a11yName() { return item.label(); }
        @Override public A11yState a11yState(UiContext ctx) { return super.a11yState(ctx).withSelected(Objects.equals(activeKey.peek(), item.key())); }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.SELECT, A11yAction.FOCUS); }
    }
}
