package io.myjava.demo;

import io.myjava.gfx.paint.Color;
import io.myjava.gfx.util.MemoryMetrics;
import io.myjava.ui.components.*;
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.core.UiHost;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.i18n.I18n;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;
import io.myjava.ui.theme.ThemeManager;
import io.myjava.ui.theme.ThemePreset;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static io.myjava.ui.Ui.*;

/**
 * MyJava UI Component Library Studio — Left-sidebar gallery showcasing 55+ native GPU components,
 * real UTF-8 .properties I18n (zh_CN / en_US / ja_JP), 6 ThemeManager presets + custom accents,
 * custom frameless TitleBar, CommandPalette (Ctrl+K), ToastHost, Drawer, and Idle: zero frames.
 */
public final class ShowcaseApp {

    static {
        I18n.addBundle("i18n/demo");
    }

    public static void main(String[] args) {
        buildApp().run();
    }

    public static MyJavaApp buildApp() {
        ThemeManager themes = new ThemeManager(ThemePreset.ROSE);
        ToastHost toastHost = new ToastHost();

        DemoPages.DemoState state = new DemoPages.DemoState(
                themes,
                toastHost,
                Signal.of("overview"),
                Signal.of(I18n.t("app.ready")),
                Signal.of(0),
                Signal.of("陈明"),
                Signal.of("mj_live_9f4e2a8c"),
                Signal.of(""),
                Signal.of("纯 Java 25 FFM 原生桌面组件库。\n零 JNI、无 WebView、静置零帧、低内存占用。"),
                Signal.of(12),
                Signal.of("2580"),
                Signal.of(true),
                Signal.of(true),
                Signal.of(true),
                Signal.of("Desktop"),
                Signal.of("Direct3D 11 + Direct2D"),
                Signal.of(72f),
                Signal.of(20f),
                Signal.of(78f),
                Signal.of(4),
                Signal.of(Color.hex("#E11D48")),
                Signal.of(LocalDate.of(2026, 12, 19)),
                Signal.of("GPU"),
                Signal.of(true),
                Signal.of(true),
                Signal.of(false),
                Signal.of(0),
                Signal.of("win32"),
                Signal.of(0),
                Signal.of(0),
                Signal.of(1),
                Signal.of(1),
                Signal.of(false),
                Signal.of(false),
                Signal.of(false)
        );

        return MyJavaApp.create(I18n.t("app.title"), 1240, 800)
                .minSize(920, 600)
                .customTitleBar(true)
                .theme(themes::current)
                .shortcut("Ctrl+K", "Command Palette", () -> state.cmdOpen().update(v -> !v))
                .shortcut("Ctrl+D", "Toggle Dark / Light Theme", themes::toggleDark)
                .shortcut("Ctrl+L", "Cycle Locale (zh/en/ja)", () -> {
                    I18n.cycleLocale();
                    state.status().set(I18n.t("action.langChanged", I18n.displayName(I18n.peekLocale())));
                })
                .shortcut("Ctrl+1", "Overview", () -> state.activePage().set("overview"))
                .shortcut("Ctrl+2", "Buttons", () -> state.activePage().set("buttons"))
                .shortcut("Ctrl+3", "Forms", () -> state.activePage().set("forms"))
                .shortcut("Ctrl+4", "Data", () -> state.activePage().set("data"))
                .root(host -> dynamic(I18n.localeSignal()::get, loc -> {
                    host.window().setTitle(I18n.t("app.title"));
                    return buildShell(host, state);
                }).widthFill().heightFill());
    }

    private static UiNode buildShell(UiHost host, DemoPages.DemoState s) {
        // Custom Frameless Top Action Bar
        UiNode leftBrand = row().gap(10f).align(AlignItems.CENTER).children(
                brandLogo(28),
                column().gap(0).children(
                        text(I18n.t("app.brand")).semibold().size(15f),
                        text(I18n.t("app.subtitle")).small().muted()
                )
        );

        UiNode centerSearch = button(I18n.t("app.searchCmd")).secondary().compact()
                .id("titlebar-cmd-btn")
                .onClick(() -> s.cmdOpen().set(true));

        UiNode rightActions = row().gap(6f).align(AlignItems.CENTER).children(
                button(() -> I18n.displayName(I18n.locale())).ghost().compact().id("btn-lang")
                        .onClick(() -> {
                            I18n.cycleLocale();
                            s.status().set(I18n.t("action.langChanged", I18n.displayName(I18n.peekLocale())));
                        }),
                button(() -> I18n.t(s.themes().currentPreset().i18nKey())).ghost().compact().id("btn-theme-cycle")
                        .onClick(() -> {
                            s.themes().cyclePreset();
                            s.status().set(I18n.t("action.themeChanged", I18n.t(s.themes().currentPreset().i18nKey())));
                        }),
                badge(() -> host.window().isGpuAccelerated() ? "GPU · D3D11" : "CPU")
                        .variant(host.window().isGpuAccelerated() ? Badge.Variant.SUCCESS : Badge.Variant.WARNING),
                badge(() -> I18n.t("app.frames", host.scheduler().renderedFrameCount()))
                        .primary().id("frame-badge")
        );

        UiNode topBar = titleBar(leftBrand, centerSearch, rightActions).id("custom-titlebar");

        // Left-Hand UI Component Library Sidebar
        List<Sidebar.NavGroup> navGroups = List.of(
                new Sidebar.NavGroup(I18n.t("nav.grp.foundations"), List.of(
                        new Sidebar.NavItem("overview", I18n.t("nav.overview"), Icon.Kind.HOME, "6"),
                        new Sidebar.NavItem("buttons", I18n.t("nav.buttons"), Icon.Kind.STAR, "6")
                )),
                new Sidebar.NavGroup(I18n.t("nav.grp.components"), List.of(
                        new Sidebar.NavItem("forms", I18n.t("nav.forms"), Icon.Kind.FILE, "15"),
                        new Sidebar.NavItem("layout", I18n.t("nav.layout"), Icon.Kind.MENU, "7"),
                        new Sidebar.NavItem("display", I18n.t("nav.display"), Icon.Kind.USER, "10"),
                        new Sidebar.NavItem("data", I18n.t("nav.data"), Icon.Kind.FOLDER, "6")
                )),
                new Sidebar.NavGroup(I18n.t("nav.grp.system"), List.of(
                        new Sidebar.NavItem("navigation", I18n.t("nav.navigation"), Icon.Kind.CHEVRON_RIGHT, "5"),
                        new Sidebar.NavItem("feedback", I18n.t("nav.feedback"), Icon.Kind.BELL, "10")
                ))
        );

        UiNode leftNav = sidebar(s.activePage(), navGroups, 232f).id("left-sidebar");

        UiNode pageArea = dynamic(s.activePage()::get, key -> scrollView(switch (key) {
            case "buttons" -> DemoPages.buttonsPage(s);
            case "forms" -> DemoPages.formsPage(s);
            case "layout" -> DemoPages.layoutPage(s);
            case "display" -> DemoPages.displayPage(s);
            case "data" -> DemoPages.dataPage(s);
            case "navigation" -> DemoPages.navigationPage(s);
            case "feedback" -> DemoPages.feedbackPage(host, s);
            default -> DemoPages.overviewPage(host, s);
        })).flexGrow(1f);

        UiNode workspace = row().widthFill().flexGrow(1f).children(leftNav, pageArea);

        // Status Bar with real Heap telemetry + Idle: 0 frames
        UiNode statusBar = row()
                .widthFill()
                .padding(7, 20)
                .gap(12f)
                .align(AlignItems.CENTER)
                .background(Theme::surface)
                .border(Theme::border, 1f)
                .children(
                        badge(I18n.t("app.idle")).success(),
                        badge(MemoryMetrics::summary).primary(),
                        text(s.status()::get).small().secondary().id("status-text"),
                        spacer(),
                        text(() -> host.window().rendererName()).small().muted()
                );

        UiNode baseShell = column().widthFill().heightFill().children(topBar, workspace, statusBar);

        // Global Overlays: Dialog, Drawer, CommandPalette, ToastHost
        UiNode modalDialog = dialog(
                s.dialogOpen(),
                I18n.t("action.openDialog"),
                column().gap(10f).children(
                        text(() -> "User: " + s.userName().get() + " | Rating: " + s.ratingVal().get() + "/5").semibold(),
                        text(() -> "Theme: " + s.themes().currentPreset() + " | Locale: " + I18n.displayName(I18n.locale())).secondary(),
                        text("Press Escape or click outside to close.").small().muted()
                ),
                button(I18n.t("ui.cancel")).ghost().onClick(() -> s.dialogOpen().set(false)),
                button(I18n.t("ui.ok")).primary().onClick(() -> {
                    s.dialogOpen().set(false);
                    s.toastHost().push("Confirmed", "Dialog action accepted", Alert.Tone.SUCCESS);
                })
        ).id("studio-dialog");

        UiNode slideDrawer = drawer(
                s.drawerOpen(),
                I18n.t("action.openDrawer"),
                column().gap(12f).children(
                        text("Slide-Over Inspector Drawer").semibold(),
                        text("Traps Tab keyboard focus and dismisses cleanly on Escape or backdrop click.").small().secondary(),
                        divider(),
                        alert(Alert.Tone.INFO, "Live Memory", MemoryMetrics.summary()),
                        button(I18n.t("action.pushToast")).primary().onClick(() ->
                                s.toastHost().push("Drawer Action", "Sent notification from Drawer", Alert.Tone.INFO))
                )
        ).id("studio-drawer");

        List<CommandPalette.Command> cmds = List.of(
                new CommandPalette.Command(I18n.t("nav.overview"), "Page", "Ctrl+1", () -> s.activePage().set("overview")),
                new CommandPalette.Command(I18n.t("nav.buttons"), "Page", "Ctrl+2", () -> s.activePage().set("buttons")),
                new CommandPalette.Command(I18n.t("nav.forms"), "Page", "Ctrl+3", () -> s.activePage().set("forms")),
                new CommandPalette.Command(I18n.t("nav.layout"), "Page", "", () -> s.activePage().set("layout")),
                new CommandPalette.Command(I18n.t("nav.display"), "Page", "", () -> s.activePage().set("display")),
                new CommandPalette.Command(I18n.t("nav.data"), "Page", "Ctrl+4", () -> s.activePage().set("data")),
                new CommandPalette.Command(I18n.t("nav.navigation"), "Page", "", () -> s.activePage().set("navigation")),
                new CommandPalette.Command(I18n.t("nav.feedback"), "Page", "", () -> s.activePage().set("feedback")),
                new CommandPalette.Command("Toggle Dark / Light Theme", "Theme", "Ctrl+D", s.themes()::toggleDark),
                new CommandPalette.Command("Switch Language (中文/EN/日本語)", "i18n", "Ctrl+L", I18n::cycleLocale)
        );
        UiNode cmdPalette = commandPalette(s.cmdOpen(), cmds).id("studio-cmd-palette");

        return stack().widthFill().heightFill().children(baseShell, s.toastHost(), slideDrawer, modalDialog, cmdPalette);
    }

    private ShowcaseApp() {}
}
