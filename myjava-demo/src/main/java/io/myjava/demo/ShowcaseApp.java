package io.myjava.demo;

import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.ui.components.FlexBox;
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.core.UiHost;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.List;
import java.util.stream.IntStream;

import static io.myjava.ui.Ui.*;

/**
 * MyJava Studio — Polished native desktop showcase demonstrating all 20+ UI components,
 * Light/Dark themes, Flexbox layout, Focus/Keymap, Accessibility Tree, and Idle: zero frames.
 */
public final class ShowcaseApp {

    public record ModuleEntry(String title, String category, String metric) {}

    public static void main(String[] args) {
        buildApp().run();
    }

    public static MyJavaApp buildApp() {
        Signal<Boolean> darkMode = Signal.of(false);
        Signal<Integer> activeTab = Signal.of(0);
        Signal<Integer> clicks = Signal.of(0);
        Signal<String> userName = Signal.of("Alex Chen");
        Signal<String> apiToken = Signal.of("mj_live_9f4e2a8c");
        Signal<String> notes = Signal.of("Built with pure Java 25 FFM.\nZero JNI, no WebView, zero frames when idle.");
        Signal<Boolean> hwAccel = Signal.of(true);
        Signal<Boolean> clearType = Signal.of(true);
        Signal<Boolean> zeroIdle = Signal.of(true);
        Signal<String> profile = Signal.of("Desktop");
        Signal<String> backendChoice = Signal.of("Direct3D 11 + Direct2D");
        Signal<Float> progress = Signal.of(68f);
        Signal<Boolean> dialogOpen = Signal.of(false);
        Signal<String> statusBanner = Signal.of("Ready — interact with any control or press Ctrl+D to toggle theme.");
        Signal<Integer> selectedItem = Signal.of(0);

        List<ModuleEntry> catalog = IntStream.rangeClosed(1, 200)
                .mapToObj(i -> new ModuleEntry(
                        String.format("Component #%03d — %s", i, sampleName(i)),
                        sampleCategory(i),
                        String.format("%.2f ms", 0.12 + (i % 9) * 0.04)
                ))
                .toList();

        return MyJavaApp.create("MyJava Studio — Pure Java 25 GPU Desktop Framework", 1180, 780)
                .minSize(860, 560)
                .customTitleBar(true)
                .theme(() -> darkMode.get() ? Theme.dark() : Theme.light())
                .shortcut("Ctrl+D", "Toggle Light / Dark theme", () -> darkMode.update(v -> !v))
                .shortcut("Ctrl+1", "Switch to Components Gallery", () -> activeTab.set(0))
                .shortcut("Ctrl+2", "Switch to Layout & ListView", () -> activeTab.set(1))
                .shortcut("Ctrl+3", "Switch to Architecture Inspector", () -> activeTab.set(2))
                .root(host -> buildRoot(
                        host, darkMode, activeTab, clicks, userName, apiToken, notes,
                        hwAccel, clearType, zeroIdle, profile, backendChoice, progress,
                        dialogOpen, statusBanner, catalog, selectedItem
                ));
    }

    private static UiNode buildRoot(
            UiHost host,
            Signal<Boolean> darkMode,
            Signal<Integer> activeTab,
            Signal<Integer> clicks,
            Signal<String> userName,
            Signal<String> apiToken,
            Signal<String> notes,
            Signal<Boolean> hwAccel,
            Signal<Boolean> clearType,
            Signal<Boolean> zeroIdle,
            Signal<String> profile,
            Signal<String> backendChoice,
            Signal<Float> progress,
            Signal<Boolean> dialogOpen,
            Signal<String> statusBanner,
            List<ModuleEntry> catalog,
            Signal<Integer> selectedItem
    ) {
        // Custom Frameless Top Action Bar (Logo + Navigation Tabs + Live Metrics + Window Controls)
        UiNode leftBrand = row().gap(10).align(AlignItems.CENTER).children(
                brandLogo(30),
                column().gap(0).children(
                        text("MyJava Studio").semibold().size(15f),
                        text("Java 25 FFM · GPU-Native").small().muted()
                )
        );

        UiNode centerNav = tabs(activeTab, List.of("Components", "Layout & List", "Inspector")).id("main-tabs");

        UiNode rightActions = row().gap(8).align(AlignItems.CENTER).children(
                badge(() -> host.window().isGpuAccelerated() ? "GPU · D3D11" : "CPU Mode")
                        .variant(host.window().isGpuAccelerated()
                                ? io.myjava.ui.components.Badge.Variant.SUCCESS
                                : io.myjava.ui.components.Badge.Variant.WARNING),
                badge(() -> "Frames: " + host.scheduler().renderedFrameCount()).primary().id("frame-badge"),
                toggleSwitch(darkMode, "Dark").id("theme-switch")
        );

        UiNode header = titleBar(leftBrand, centerNav, rightActions).id("custom-titlebar");

        // Main Reactive Tab Body
        UiNode tabBody = dynamic(activeTab::get, idx -> switch (idx) {
            case 1 -> buildLayoutTab(catalog, selectedItem);
            case 2 -> buildInspectorTab(host);
            default -> buildComponentsTab(
                    clicks, userName, apiToken, notes,
                    hwAccel, clearType, zeroIdle, profile,
                    backendChoice, progress, dialogOpen, statusBanner
            );
        }).flexGrow(1f);

        // Bottom Status Bar
        UiNode statusBar = row()
                .widthFill()
                .padding(8, 24)
                .gap(12)
                .align(AlignItems.CENTER)
                .background(Theme::surface)
                .border(Theme::border, 1f)
                .children(
                        badge("Idle: 0 frames").success(),
                        text(statusBanner::get).small().secondary().id("status-text"),
                        spacer(),
                        text(() -> host.window().rendererName()).small().muted()
                );

        UiNode shell = column()
                .widthFill().heightFill()
                .children(header, tabBody, statusBar);

        UiNode modal = dialog(
                dialogOpen,
                "Build Configuration Summary",
                column().gap(10).children(
                        text(() -> "Developer: " + userName.get()).semibold(),
                        text(() -> "Backend: " + backendChoice.get() + "  |  Profile: " + profile.get()).secondary(),
                        text(() -> "Build Readiness: " + Math.round(progress.get()) + "%  |  Clicks: " + clicks.get()).secondary(),
                        text("Press Escape or click outside to dismiss this modal dialog.").small().muted()
                ),
                button("Cancel").ghost().onClick(() -> dialogOpen.set(false)),
                button("Confirm Build").primary().onClick(() -> {
                    statusBanner.set("Confirmed native build for " + userName.get() + " (" + backendChoice.get() + ")");
                    dialogOpen.set(false);
                })
        ).id("summary-dialog");

        return stack().widthFill().heightFill().children(shell, modal);
    }

    private static UiNode buildComponentsTab(
            Signal<Integer> clicks,
            Signal<String> userName,
            Signal<String> apiToken,
            Signal<String> notes,
            Signal<Boolean> hwAccel,
            Signal<Boolean> clearType,
            Signal<Boolean> zeroIdle,
            Signal<String> profile,
            Signal<String> backendChoice,
            Signal<Float> progress,
            Signal<Boolean> dialogOpen,
            Signal<String> statusBanner
    ) {
        // Hero Card
        UiNode hero = box()
                .widthFill()
                .padding(22, 26)
                .radius(14f)
                .gap(14)
                .gradient(t -> t.isDark()
                        ? LinearGradient.diagonal(Color.hex("#1B2542"), Color.hex("#271F4A"))
                        : LinearGradient.diagonal(Color.hex("#EEF2FF"), Color.hex("#F5F3FF")))
                .border(t -> t.primary().withAlpha(0.25f), 1f)
                .shadow(Theme::shadowSm)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                column().gap(4).children(
                                        text(() -> "Welcome back, " + (userName.get().isEmpty() ? "Developer" : userName.get())).title(),
                                        text("Pure Java 25 declarative UI with retained scene graph, DirectWrite ClearType text, and zero-frame idle.").secondary()
                                ),
                                badge(() -> "Clicks: " + clicks.get()).primary().id("click-badge")
                        ),
                        row().gap(10).align(AlignItems.CENTER).children(
                                button("Primary Action").primary().id("btn-primary").onClick(() -> {
                                    clicks.update(v -> v + 1);
                                    statusBanner.set("Primary button clicked (" + clicks.peek() + " times)");
                                }),
                                button("Secondary").secondary().onClick(() -> {
                                    clicks.update(v -> v + 1);
                                    statusBanner.set("Secondary action triggered");
                                }),
                                button("Ghost").ghost().onClick(() -> statusBanner.set("Ghost action triggered")),
                                button("Danger").danger().onClick(() -> {
                                    clicks.set(0);
                                    statusBanner.set("Counter reset to 0");
                                }),
                                button("Disabled").secondary().disabled(true),
                                spacer(),
                                button("Launch Modal Dialog").primary().id("btn-dialog").onClick(() -> dialogOpen.set(true))
                        )
                );

        // Left Column Card: Text Inputs & Forms
        UiNode formCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Inputs & Text Editing").heading(),
                                badge("IME · Clipboard").primary()
                        ),
                        divider(),
                        column().gap(6).children(
                                text("Display Name (live-synced with header)").small().semibold().secondary(),
                                textInput(userName)
                                        .id("input-name")
                                        .placeholder("Enter your name...")
                                        .onSubmit(val -> statusBanner.set("Submitted name: " + val))
                        ),
                        column().gap(6).children(
                                text("Access Token (masked password input)").small().semibold().secondary(),
                                textInput(apiToken)
                                        .id("input-token")
                                        .password(true)
                                        .placeholder("Enter secret token...")
                        ),
                        column().gap(6).children(
                                row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                        text("Release Notes (multi-line TextArea)").small().semibold().secondary(),
                                        text(() -> notes.get().length() + " chars").small().muted()
                                ),
                                textArea(notes)
                                        .id("input-notes")
                                        .height(104f)
                                        .placeholder("Write multi-line release notes...")
                        ),
                        row().gap(10).justify(JustifyContent.END).children(
                                button("Clear Notes").ghost().onClick(() -> notes.set("")),
                                button("Save Profile").primary().onClick(() ->
                                        statusBanner.set("Saved profile for " + userName.peek()))
                        )
                );

        // Right Column Card: Toggles, Select, Radio & Slider
        UiNode controlsCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Selection, Toggles & Meters").heading(),
                                badge("Reactive Signals").success()
                        ),
                        divider(),
                        column().gap(8).children(
                                text("Rendering Options").small().semibold().secondary(),
                                checkbox(hwAccel, "Hardware GPU Acceleration (Direct3D 11)").id("cb-hw"),
                                checkbox(clearType, "DirectWrite Subpixel ClearType Shaping"),
                                toggleSwitch(zeroIdle, "Enforce Idle: Zero Frames Scheduling")
                        ),
                        divider(),
                        column().gap(6).children(
                                text("Density Profile (RadioGroup)").small().semibold().secondary(),
                                radioGroup(profile, List.of("Desktop", "Compact", "High-DPI"), true)
                        ),
                        column().gap(6).children(
                                text("Graphics Pipeline (Select Overlay)").small().semibold().secondary(),
                                select(backendChoice, List.of(
                                        "Direct3D 11 + Direct2D",
                                        "Metal (macOS SPI)",
                                        "Vulkan (Linux SPI)",
                                        "Built-in CPU Rasterizer"
                                )).id("select-backend")
                        ),
                        column().gap(8).children(
                                row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                        text("Build Progress (Slider -> ProgressBar)").small().semibold().secondary(),
                                        badge(() -> Math.round(progress.get()) + "%").primary()
                                ),
                                slider(progress, 0f, 100f, 1f).id("slider-progress"),
                                progressBar(() -> progress.get() / 100f).barHeight(10f)
                        )
                );

        FlexBox page = column()
                .widthFill()
                .padding(22, 26)
                .gap(20)
                .children(
                        hero,
                        row().widthFill().gap(20).align(AlignItems.STRETCH).children(formCard, controlsCard)
                );

        return scrollView(page).id("components-scroll");
    }

    private static UiNode buildLayoutTab(List<ModuleEntry> catalog, Signal<Integer> selectedItem) {
        UiNode statsRow = row().widthFill().gap(16).children(
                metricCard("Idle Overhead", "0 Frames", "Blocks on Win32 GetMessageW", io.myjava.ui.components.Badge.Variant.SUCCESS),
                metricCard("Native Bridge", "Java 25 FFM", "Zero JNI / Zero C glue", io.myjava.ui.components.Badge.Variant.PRIMARY),
                metricCard("Runtime Deps", "0 JARs", "Pure JDK standard library", io.myjava.ui.components.Badge.Variant.PRIMARY),
                metricCard("UI Components", "20+ Ready", "Flexbox + A11y + Theme", io.myjava.ui.components.Badge.Variant.WARNING)
        );

        UiNode listCard = card()
                .flexGrow(1.5f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Virtualized ListView (200 Items)").heading(),
                                badge("O(visible) paint").success()
                        ),
                        text("Scroll with mouse wheel or focus and navigate with Up / Down arrow keys.").small().muted(),
                        listView(catalog, selectedItem, ModuleEntry::title, ModuleEntry::metric)
                                .height(360f)
                                .id("demo-listview")
                );

        UiNode detailCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        text("Selected Item Inspector").heading(),
                        divider(),
                        badge(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            return catalog.get(idx).category();
                        }).primary(),
                        text(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            return catalog.get(idx).title();
                        }).heading(),
                        text(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            return "Measured frame cost: " + catalog.get(idx).metric();
                        }).secondary(),
                        divider(),
                        text("Flexbox Alignment Demo").small().semibold().secondary(),
                        row().widthFill().padding(12).radius(8f)
                                .background(Theme::surfaceMuted)
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .align(AlignItems.CENTER)
                                .children(
                                        badge("Start").primary(),
                                        badge("Center").success(),
                                        badge("End").warning()
                                ),
                        row().gap(8).children(
                                button("Previous").secondary().onClick(() ->
                                        selectedItem.update(i -> Math.max(0, i - 1))),
                                button("Next").primary().onClick(() ->
                                        selectedItem.update(i -> Math.min(catalog.size() - 1, i + 1)))
                        )
                );

        FlexBox page = column()
                .widthFill()
                .padding(22, 26)
                .gap(20)
                .children(
                        statsRow,
                        row().widthFill().gap(20).align(AlignItems.STRETCH).children(listCard, detailCard)
                );
        return scrollView(page);
    }

    private static UiNode buildInspectorTab(UiHost host) {
        UiNode diagCard = card()
                .flexGrow(1f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Live Runtime Diagnostics").heading(),
                                badge("Retained Scene").primary()
                        ),
                        divider(),
                        kvRow("Graphics Backend", () -> host.window().rendererName()),
                        kvRow("GPU Accelerated", () -> host.window().isGpuAccelerated() ? "Yes (Hardware D3D11)" : "No (CPU Rasterizer)"),
                        kvRow("Window Logical Size", () -> String.format("%.0f x %.0f @ %.0f%% DPI",
                                host.window().logicalSize().width(),
                                host.window().logicalSize().height(),
                                host.window().dpiScale() * 100f)),
                        kvRow("Total Frames Rendered", () -> String.valueOf(host.scheduler().renderedFrameCount())),
                        kvRow("Last Scene Paint Time", () -> String.format("%.3f ms", host.scene().lastPaintMillis())),
                        kvRow("A11y Tree Node Count", () -> String.valueOf(host.a11yTree().nodeCount())),
                        divider(),
                        text("Registered Global Keymap").small().semibold().secondary(),
                        buildKeymapList(host.keymap())
                );

        UiNode a11yCard = card()
                .flexGrow(1.3f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Accessibility Tree Snapshot").heading(),
                                badge("Windows UIA · A11y").success()
                        ),
                        text("Updated incrementally via A11yTreeDiff on every committed frame.").small().muted(),
                        divider(),
                        box().widthFill().padding(14).radius(8f)
                                .background(Theme::surfaceMuted)
                                .child(text(() -> {
                                    List<String> lines = host.a11yTree().formatOutline();
                                    int limit = Math.min(lines.size(), 22);
                                    String joined = String.join("\n", lines.subList(0, limit));
                                    if (lines.size() > limit) {
                                        joined += "\n... (" + (lines.size() - limit) + " more nodes)";
                                    }
                                    return joined;
                                }).mono().small())
                );

        FlexBox page = column()
                .widthFill()
                .padding(22, 26)
                .gap(20)
                .children(
                        row().widthFill().gap(20).align(AlignItems.STRETCH).children(diagCard, a11yCard)
                );
        return scrollView(page);
    }

    private static UiNode buildKeymapList(Keymap keymap) {
        FlexBox col = column().gap(8);
        for (Keymap.Binding b : keymap.bindings().values()) {
            col.child(row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                    text(b.description()).small().secondary(),
                    badge(b.stroke().displayLabel()).primary()
            ));
        }
        return col;
    }

    private static UiNode metricCard(String label, String value, String sub, io.myjava.ui.components.Badge.Variant v) {
        return card()
                .flexGrow(1f)
                .padding(16)
                .gap(6)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(label).small().muted(),
                                badge(v == io.myjava.ui.components.Badge.Variant.SUCCESS ? "LIVE" : "CORE").variant(v)
                        ),
                        text(value).title(),
                        text(sub).small().secondary()
                );
    }

    private static UiNode kvRow(String key, java.util.function.Supplier<String> val) {
        return row().widthFill().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                text(key).small().muted(),
                text(val).small().semibold()
        );
    }

    private static String sampleName(int i) {
        String[] names = {
                "Retained Scene Node", "DirectWrite Text Layout", "SDF Rounded Card",
                "Flexbox Row Container", "UI Automation Node", "Reactive Signal Binding",
                "Focus Ring Overlay", "SwapChain Flip Buffer"
        };
        return names[(i - 1) % names.length];
    }

    private static String sampleCategory(int i) {
        String[] cats = {"GFX Kernel", "Platform FFM", "UI Layout", "Accessibility"};
        return cats[(i - 1) % cats.length];
    }

    private ShowcaseApp() {}
}
