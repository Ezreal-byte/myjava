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
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.Set;

/**
 * Custom frameless desktop top action bar supporting native window drag-to-move,
 * double-click maximize/restore, custom left/center/right slots, and crisp vector window controls.
 */
public final class TitleBar extends FlexBox {

    public TitleBar(UiNode leftSlot, UiNode centerSlot, UiNode rightSlot) {
        super(FlexDirection.ROW);
        widthFill();
        height(52f);
        padding(0f, 10f, 0f, 18f);
        gap(12f);
        align(AlignItems.CENTER);
        background(Theme::surface);

        if (leftSlot != null) addChildInternal(leftSlot);
        addChildInternal(new DragSpacer());
        if (centerSlot != null) addChildInternal(centerSlot);
        addChildInternal(new DragSpacer());
        if (rightSlot != null) addChildInternal(rightSlot);

        // Subtle separator before window controls
        addChildInternal(new Divider(true).height(20f));

        // Native-feel Minimize / Maximize-Restore / Close controls
        FlexBox controls = new FlexBox(FlexDirection.ROW)
                .gap(4f)
                .align(AlignItems.CENTER)
                .children(
                        new ChromeButton(ChromeKind.MINIMIZE),
                        new ChromeButton(ChromeKind.MAXIMIZE),
                        new ChromeButton(ChromeKind.CLOSE)
                );
        addChildInternal(controls);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        super.paint(canvas, ctx);
        Rect b = bounds();
        // Crisp 1px bottom hairline
        canvas.fillRect(new Rect(b.x(), b.bottom() - 1f, b.width(), 1f), ctx.theme().border());
    }

    @Override
    public boolean onEvent(InputEvent event, UiContext ctx) {
        if (event instanceof InputEvent.MouseDown m && m.button() == MouseButton.LEFT) {
            if (m.clickCount() >= 2) {
                ctx.window().toggleMaximize();
            } else {
                ctx.window().startDragMove();
            }
            return true;
        }
        return false;
    }

    private static final class DragSpacer extends UiNode {
        DragSpacer() {
            layout.flexGrow = 1f;
            layout.height = io.myjava.ui.layout.Length.FILL;
        }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            return new Size(constraints.clampWidth(16f), constraints.clampHeight(52f));
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {}

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            if (event instanceof InputEvent.MouseDown m && m.button() == MouseButton.LEFT) {
                if (m.clickCount() >= 2) {
                    ctx.window().toggleMaximize();
                } else {
                    ctx.window().startDragMove();
                }
                return true;
            }
            return false;
        }
    }

    private enum ChromeKind { MINIMIZE, MAXIMIZE, CLOSE }

    private static final class ChromeButton extends UiNode {
        private final ChromeKind kind;

        ChromeButton(ChromeKind kind) {
            this.kind = kind;
            width(36f);
            height(32f);
            id("win-" + kind.name().toLowerCase());
        }

        @Override public boolean isFocusable() { return false; }
        @Override public CursorType cursor() { return CursorType.POINTER; }

        @Override
        public Size measure(LayoutConstraints constraints, UiContext ctx) {
            return new Size(36f, 32f);
        }

        @Override
        public void paint(Canvas canvas, UiContext ctx) {
            Theme t = ctx.theme();
            Rect b = bounds();
            boolean hovered = ctx.isHovered(this);
            boolean pressed = ctx.isActive(this);

            Color fg = t.textSecondary();
            if (kind == ChromeKind.CLOSE) {
                if (pressed) {
                    canvas.fillRoundedRect(b, CornerRadius.all(7f), Color.hex("#BE123C"));
                    fg = Color.WHITE;
                } else if (hovered) {
                    canvas.fillRoundedRect(b, CornerRadius.all(7f), Color.hex("#E11D48"));
                    fg = Color.WHITE;
                }
            } else {
                if (pressed) {
                    canvas.fillRoundedRect(b, CornerRadius.all(7f), t.border());
                    fg = t.textPrimary();
                } else if (hovered) {
                    canvas.fillRoundedRect(b, CornerRadius.all(7f), t.surfaceMuted());
                    fg = t.textPrimary();
                }
            }

            float cx = b.centerX();
            float cy = b.centerY();
            Stroke iconStroke = new Stroke(fg, 1.45f);
            switch (kind) {
                case MINIMIZE -> canvas.drawLine(cx - 5f, cy + 1f, cx + 5f, cy + 1f, iconStroke);
                case MAXIMIZE -> {
                    if (ctx.window() != null && ctx.window().isMaximized()) {
                        canvas.strokeRoundedRect(new Rect(cx - 5f, cy - 3.5f, 8f, 8f), CornerRadius.all(1.5f), iconStroke);
                        canvas.drawLine(cx - 3f, cy - 5.5f, cx + 5f, cy - 5.5f, iconStroke);
                        canvas.drawLine(cx + 5f, cy - 5.5f, cx + 5f, cy + 2.5f, iconStroke);
                    } else {
                        canvas.strokeRoundedRect(new Rect(cx - 4.8f, cy - 4.8f, 9.6f, 9.6f), CornerRadius.all(1.8f), iconStroke);
                    }
                }
                case CLOSE -> {
                    canvas.drawLine(cx - 4.5f, cy - 4.5f, cx + 4.5f, cy + 4.5f, iconStroke);
                    canvas.drawLine(cx + 4.5f, cy - 4.5f, cx - 4.5f, cy + 4.5f, iconStroke);
                }
            }
        }

        @Override
        public boolean onEvent(InputEvent event, UiContext ctx) {
            if (event instanceof InputEvent.MouseDown m && m.button() == MouseButton.LEFT) {
                return true;
            }
            if (event instanceof InputEvent.MouseUp m && m.button() == MouseButton.LEFT && bounds().contains(m.x(), m.y())) {
                switch (kind) {
                    case MINIMIZE -> ctx.window().minimize();
                    case MAXIMIZE -> ctx.window().toggleMaximize();
                    case CLOSE -> ctx.window().close();
                }
                return true;
            }
            return false;
        }

        @Override public A11yRole a11yRole() { return A11yRole.BUTTON; }
        @Override public String a11yName() {
            return switch (kind) {
                case MINIMIZE -> "Minimize";
                case MAXIMIZE -> "Maximize";
                case CLOSE -> "Close";
            };
        }
        @Override public Set<A11yAction> a11yActions() { return Set.of(A11yAction.CLICK); }
    }
}
