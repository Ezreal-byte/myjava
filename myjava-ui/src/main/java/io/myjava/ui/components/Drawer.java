package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.MouseButton;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

/**
 * Right-side slide-over modal Drawer panel with backdrop, Escape dismissal, and focus trapping.
 */
public final class Drawer extends UiNode {
    private final Signal<Boolean> open;
    private final String title;
    private final FlexBox panel;
    private float drawerWidth = 380f;

    public Drawer(Signal<Boolean> open, String title, UiNode body) {
        this.open = open;
        this.title = title;
        this.panel = new FlexBox(FlexDirection.COLUMN)
                .padding(22f)
                .gap(16f)
                .background(Theme::surfaceElevated)
                .border(Theme::border, 1f)
                .shadow(Theme::shadowLg)
                .children(
                        new FlexBox(FlexDirection.ROW)
                                .widthFill()
                                .align(AlignItems.CENTER)
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .children(
                                        new Text(title).heading(),
                                        new IconButton(Icon.Kind.CLOSE, "Close drawer").onClick(() -> open.set(false))
                                ),
                        new Divider(false),
                        new ScrollView(body).flexGrow(1f)
                );
        addChildInternal(panel);
    }

    public Drawer drawerWidth(float w) { this.drawerWidth = Math.max(240f, w); return this; }
    @Override public Drawer id(String testId) { super.id(testId); return this; }

    @Override public boolean isVisible() { return Boolean.TRUE.equals(open.get()); }
    @Override public boolean isModalScope() { return isVisible(); }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        if (!isVisible()) return Size.ZERO;
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 800f;
        float h = Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 600f;
        float pw = Math.min(drawerWidth, w - 40f);
        panel.measure(LayoutConstraints.tight(pw, h), ctx);
        return new Size(w, h);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        if (!isVisible()) return;
        float pw = Math.min(drawerWidth, Math.max(220f, bounds.width() - 40f));
        panel.arrange(new Rect(bounds.right() - pw, bounds.y(), pw, bounds.height()), ctx);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        if (!isVisible()) return;
        canvas.fillRect(bounds(), ctx.theme().overlayBackdrop());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (!isVisible()) return false;
        switch (event) {
            case InputEvent.KeyDown k when k.key() == KeyCode.ESCAPE -> { open.set(false); return true; }
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && !panel.bounds().contains(m.x(), m.y()) -> {
                open.set(false);
                return true;
            }
            default -> { return false; }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.DIALOG; }
    @Override public String a11yName() { return title; }
}
