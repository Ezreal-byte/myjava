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
import io.myjava.ui.i18n.I18n;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.Locale;

/**
 * Global {@code Ctrl+K} CommandPalette modal with live search filtering and instant action execution.
 */
public final class CommandPalette extends UiNode {
    public record Command(String title, String category, String shortcut, Runnable action) {}

    private final Signal<Boolean> open;
    private final Signal<String> query = Signal.of("");
    private final List<Command> commands;
    private final FlexBox card;

    public CommandPalette(Signal<Boolean> open, List<Command> commands) {
        this.open = open;
        this.commands = List.copyOf(commands);

        TextInput searchBox = new TextInput(query)
                .id("cmd-search")
                .placeholder(I18n.t("ui.commandPlaceholder"));

        UiNode results = new Dynamic<>(query::get, q -> {
            String filter = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
            List<Command> matched = this.commands.stream()
                    .filter(c -> filter.isEmpty()
                            || c.title().toLowerCase(Locale.ROOT).contains(filter)
                            || c.category().toLowerCase(Locale.ROOT).contains(filter))
                    .limit(8)
                    .toList();
            FlexBox list = new FlexBox(FlexDirection.COLUMN).widthFill().gap(4f);
            if (matched.isEmpty()) {
                list.child(new Text(I18n.t("ui.noData")).small().muted());
            } else {
                for (Command cmd : matched) {
                    list.child(new Button(cmd.category() + "  ·  " + cmd.title()
                            + (cmd.shortcut().isEmpty() ? "" : "   [" + cmd.shortcut() + "]"))
                            .ghost().widthFill().onClick(() -> {
                                open.set(false);
                                query.set("");
                                if (cmd.action() != null) cmd.action().run();
                            }));
                }
            }
            return list;
        });

        this.card = new FlexBox(FlexDirection.COLUMN)
                .padding(18f)
                .gap(12f)
                .radius(14f)
                .background(Theme::surfaceElevated)
                .border(Theme::border, 1f)
                .shadow(Theme::shadowLg)
                .children(
                        new FlexBox(FlexDirection.ROW).widthFill().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                new FlexBox(FlexDirection.ROW).gap(8f).align(AlignItems.CENTER).children(
                                        new Icon(Icon.Kind.SEARCH, 16f).primary(),
                                        new Text("Command Palette").semibold()
                                ),
                                new Kbd("Esc")
                        ),
                        searchBox,
                        new Divider(false),
                        results
                );
        addChildInternal(card);
    }

    @Override public CommandPalette id(String testId) { super.id(testId); return this; }
    @Override public boolean isVisible() { return Boolean.TRUE.equals(open.get()); }
    @Override public boolean isModalScope() { return isVisible(); }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        if (!isVisible()) return Size.ZERO;
        float w = Float.isFinite(constraints.maxWidth()) ? constraints.maxWidth() : 800f;
        float h = Float.isFinite(constraints.maxHeight()) ? constraints.maxHeight() : 600f;
        card.measure(LayoutConstraints.loose(Math.min(540f, w - 48f), Math.max(160f, h - 120f)), ctx);
        return new Size(w, h);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        if (!isVisible()) return;
        float cw = Math.min(540f, Math.max(260f, bounds.width() - 48f));
        Size cs = card.measure(LayoutConstraints.loose(cw, Math.max(160f, bounds.height() - 120f)), ctx);
        float cx = bounds.x() + (bounds.width() - cw) * 0.5f;
        float cy = bounds.y() + Math.min(90f, Math.max(24f, (bounds.height() - cs.height()) * 0.25f));
        card.arrange(new Rect(cx, cy, cw, cs.height()), ctx);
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
            case InputEvent.MouseUp m when m.button() == MouseButton.LEFT && !card.bounds().contains(m.x(), m.y()) -> {
                open.set(false);
                return true;
            }
            default -> { return false; }
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.DIALOG; }
    @Override public String a11yName() { return "Command Palette"; }
}
