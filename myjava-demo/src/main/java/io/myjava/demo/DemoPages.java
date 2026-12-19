package io.myjava.demo;

import io.myjava.gfx.paint.Color;
import io.myjava.gfx.util.MemoryMetrics;
import io.myjava.ui.components.*;
import io.myjava.ui.core.UiHost;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.i18n.I18n;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;
import io.myjava.ui.theme.ThemeManager;
import io.myjava.ui.theme.ThemePreset;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static io.myjava.ui.Ui.*;

/**
 * Eight categorized interactive showcase pages demonstrating all 55+ native MyJava UI components.
 */
final class DemoPages {
    record DemoState(
            ThemeManager themes,
            ToastHost toastHost,
            Signal<String> activePage,
            Signal<String> status,
            Signal<Integer> clicks,
            Signal<String> userName,
            Signal<String> password,
            Signal<String> searchQuery,
            Signal<String> notes,
            Signal<Integer> qty,
            Signal<String> otp,
            Signal<Boolean> cb1,
            Signal<Boolean> cb2,
            Signal<Boolean> sw1,
            Signal<String> radioVal,
            Signal<String> selectVal,
            Signal<Float> sliderVal,
            Signal<Float> rangeLow,
            Signal<Float> rangeHigh,
            Signal<Integer> ratingVal,
            Signal<Color> accentColor,
            Signal<LocalDate> pickedDate,
            Signal<String> segmentedVal,
            Signal<Boolean> chipJava,
            Signal<Boolean> chipGpu,
            Signal<Boolean> chipFfm,
            Signal<Integer> tableSel,
            Signal<String> treeSel,
            Signal<Integer> listSel,
            Signal<Integer> innerTab,
            Signal<Integer> pageNum,
            Signal<Integer> stepIdx,
            Signal<Boolean> dialogOpen,
            Signal<Boolean> drawerOpen,
            Signal<Boolean> cmdOpen
    ) {}

    record ServiceRow(String name, String backend, String latency, String status) {}
    record CatalogItem(String title, String category, String metric) {}

    private static final List<ServiceRow> TABLE_DATA = List.of(
            new ServiceRow("Win32 + D3D11 + D2D", "FFM GPU", "0.32 ms", "Active"),
            new ServiceRow("DirectWrite Shaper", "LRU Cache", "0.08 ms", "Active"),
            new ServiceRow("Windows UI Automation", "COM Upcall", "0.05 ms", "Active"),
            new ServiceRow("macOS Cocoa + Metal", "FFM ObjC", "0.35 ms", "Ready"),
            new ServiceRow("Linux XCB + Vulkan", "FFM XCB", "0.38 ms", "Ready"),
            new ServiceRow("SDF CPU Rasterizer", "Pure Java", "1.90 ms", "Fallback")
    );

    private static final List<CatalogItem> LIST_DATA = IntStream.rangeClosed(1, 200)
            .mapToObj(i -> new CatalogItem(
                    String.format("Widget Entry #%03d — Retained Scene Node", i),
                    i % 2 == 0 ? "GFX" : "UI",
                    String.format("%.2f ms", 0.10 + (i % 7) * 0.04)
            )).toList();

    private DemoPages() {}

    static UiNode pageHeader(String titleKey, String subKey, String countBadge) {
        return row().widthFill().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                column().gap(4f).children(
                        text(I18n.t(titleKey)).title(),
                        text(I18n.t(subKey)).secondary()
                ),
                badge(countBadge).primary()
        );
    }

    // 1. Overview, Real i18n & Multi-Theme
    static UiNode overviewPage(UiHost host, DemoState s) {
        FlexBox themeBtns = row().gap(8f).align(AlignItems.CENTER);
        for (ThemePreset preset : ThemePreset.values()) {
            boolean isCur = s.themes().currentPreset() == preset;
            Button b = button(I18n.t(preset.i18nKey())).compact().id("theme-" + preset.name().toLowerCase())
                    .onClick(() -> {
                        s.themes().setPreset(preset);
                        s.status().set(I18n.t("action.themeChanged", I18n.t(preset.i18nKey())));
                    });
            themeBtns.child(isCur ? b.primary() : b.secondary());
        }

        FlexBox langBtns = row().gap(8f).align(AlignItems.CENTER);
        for (Locale loc : I18n.supportedLocales()) {
            boolean isCur = loc.equals(I18n.peekLocale());
            Button b = button(I18n.displayName(loc)).compact().id("lang-" + loc.getLanguage())
                    .onClick(() -> {
                        I18n.setLocale(loc);
                        s.status().set(I18n.t("action.langChanged", I18n.displayName(loc)));
                    });
            langBtns.child(isCur ? b.primary() : b.secondary());
        }

        FlexBox iconRow1 = row().gap(14f).align(AlignItems.CENTER);
        FlexBox iconRow2 = row().gap(14f).align(AlignItems.CENTER);
        Icon.Kind[] kinds = Icon.Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            UiNode cell = column().gap(4f).align(AlignItems.CENTER).children(
                    box().width(36).height(36).radius(8f).background(Theme::surfaceMuted)
                            .justify(JustifyContent.CENTER).align(AlignItems.CENTER)
                            .child(icon(kinds[i], 18f).primary()),
                    text(kinds[i].name().toLowerCase()).small().muted()
            );
            if (i < 11) iconRow1.child(cell); else iconRow2.child(cell);
        }

        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.overview.title", "sec.overview.sub", "55+ Widgets"),
                row().widthFill().gap(14f).children(
                        statCard("Idle Overhead", () -> "0 Frames", "LIVE", Badge.Variant.SUCCESS, "Win32 GetMessageW"),
                        statCard("JVM Heap", MemoryMetrics::summary, "TUNED", Badge.Variant.PRIMARY, "SerialGC + CompactHeaders"),
                        statCard("Core Deps", () -> "0 JARs", "PURE", Badge.Variant.SUCCESS, "Java 25 FFM Standard Lib"),
                        statCard("Rendered Frames", () -> String.valueOf(host.scheduler().renderedFrameCount()), "DEMAND", Badge.Variant.WARNING, host.window().rendererName())
                ),
                card().widthFill().gap(14f).children(
                        text("ThemeManager · 6 Presets + Custom Accent").heading(),
                        divider(),
                        themeBtns,
                        row().gap(12f).align(AlignItems.CENTER).children(
                                text("Live Brand Accent:").small().semibold().secondary(),
                                colorPicker(s.accentColor()).id("overview-accent").onChange(c -> {
                                    s.themes().setAccent(c);
                                    s.toastHost().push("Theme Updated", "Applied custom accent color", Alert.Tone.SUCCESS);
                                })
                        )
                ),
                card().widthFill().gap(12f).children(
                        text("I18n · UTF-8 .properties Multi-Locale").heading(),
                        divider(),
                        langBtns
                ),
                card().widthFill().gap(12f).children(
                        row().widthFill().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Vector Icon Library (22 Built-in Primitives)").heading(),
                                badge("Zero Icon Font").primary()
                        ),
                        divider(),
                        iconRow1,
                        iconRow2
                )
        );
    }

    // 2. Buttons & Actions
    static UiNode buttonsPage(DemoState s) {
        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.buttons.title", "sec.buttons.sub", "6 Controls"),
                card().widthFill().gap(14f).children(
                        row().widthFill().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Button Variants").heading(),
                                badge(() -> "Clicks: " + s.clicks().get()).primary().id("btn-clicks-badge")
                        ),
                        divider(),
                        row().gap(10f).align(AlignItems.CENTER).children(
                                button("Primary").primary().id("demo-btn-primary").onClick(() -> s.clicks().update(v -> v + 1)),
                                button("Secondary").secondary().onClick(() -> s.clicks().update(v -> v + 1)),
                                button("Ghost").ghost().onClick(() -> s.clicks().update(v -> v + 1)),
                                button("Danger").danger().onClick(() -> s.clicks().set(0)),
                                button("Disabled").secondary().disabled(true)
                        )
                ),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(
                        card().flexGrow(1f).gap(14f).children(
                                text("IconButton & ButtonGroup").heading(),
                                divider(),
                                row().gap(10f).align(AlignItems.CENTER).children(
                                        iconButton(Icon.Kind.PLUS, "Add").filled(true).onClick(() -> s.clicks().update(v -> v + 1)),
                                        iconButton(Icon.Kind.SEARCH, "Search").onClick(() -> s.cmdOpen().set(true)),
                                        iconButton(Icon.Kind.BELL, "Notify").onClick(() -> s.toastHost().push("Notification", "Triggered from IconButton", Alert.Tone.INFO)),
                                        iconButton(Icon.Kind.SETTINGS, "Settings").onClick(() -> s.status().set("Opened Settings"))
                                ),
                                buttonGroup(
                                        button("Day").ghost().compact().onClick(() -> s.segmentedVal().set("Day")),
                                        button("Week").primary().compact().onClick(() -> s.segmentedVal().set("Week")),
                                        button("Month").ghost().compact().onClick(() -> s.segmentedVal().set("Month"))
                                )
                        ),
                        card().flexGrow(1f).gap(14f).children(
                                text("SegmentedControl, DropdownMenu & Kbd").heading(),
                                divider(),
                                segmentedControl(s.segmentedVal(), List.of("GPU", "CPU", "Headless")).id("demo-segmented"),
                                row().gap(12f).align(AlignItems.CENTER).children(
                                        dropdownMenu("Actions", List.of(
                                                new DropdownMenu.MenuItem("New Window", "Ctrl+N", false, () -> s.toastHost().push("Menu", "New Window", Alert.Tone.INFO)),
                                                new DropdownMenu.MenuItem("Export Snapshot", "Ctrl+S", false, () -> s.toastHost().push("Menu", "Exported Snapshot", Alert.Tone.SUCCESS)),
                                                new DropdownMenu.MenuItem("Reset State", "Del", true, () -> s.clicks().set(0))
                                        )).id("demo-dropdown"),
                                        row().gap(4f).align(AlignItems.CENTER).children(kbd("Ctrl"), text("+").small().muted(), kbd("K"))
                                )
                        )
                )
        );
    }

    // 3. Forms & Inputs
    static UiNode formsPage(DemoState s) {
        UiNode leftCol = card().flexGrow(1f).gap(14f).children(
                text("Text, Search, Number & OTP").heading(),
                divider(),
                formField("Display Name", true,
                        textInput(s.userName()).id("input-name").placeholder("Enter name..."),
                        () -> s.userName().get().trim().length() < 2 ? "Name must be at least 2 characters" : "Live-validated field",
                        () -> s.userName().get().trim().length() < 2),
                formField("Password / API Key", false,
                        textInput(s.password()).password(true).id("input-pwd"),
                        () -> "Masked native input with clipboard support", () -> false),
                formField("SearchInput", false,
                        searchInput(s.searchQuery(), I18n.t("ui.search")),
                        () -> "Query: " + s.searchQuery().get(), () -> false),
                row().gap(16f).align(AlignItems.CENTER).children(
                        column().gap(6f).children(
                                text("NumberInput").small().semibold().secondary(),
                                numberInput(s.qty(), 0, 99, 1).id("demo-number")
                        ),
                        column().gap(6f).children(
                                text("OtpInput (6-digit)").small().semibold().secondary(),
                                otpInput(s.otp(), 6).id("demo-otp")
                        )
                ),
                formField("Release Notes (TextArea)", false,
                        textArea(s.notes()).height(86f).id("input-notes"),
                        () -> s.notes().get().length() + " chars", () -> false)
        );

        UiNode rightCol = card().flexGrow(1f).gap(14f).children(
                text("Choices, Sliders, Rating & DatePicker").heading(),
                divider(),
                checkbox(s.cb1(), "Direct3D 11 Hardware Acceleration").id("demo-cb1"),
                checkbox(s.cb2(), "DirectWrite ClearType Subpixel Text"),
                toggleSwitch(s.sw1(), "Zero-Frame Idle Scheduling").id("demo-sw1"),
                radioGroup(s.radioVal(), List.of("Desktop", "Compact", "Touch"), true),
                select(s.selectVal(), List.of("Direct3D 11 + Direct2D", "Metal (macOS)", "Vulkan (Linux)", "CPU Rasterizer")).id("demo-select"),
                column().gap(6f).children(
                        row().widthFill().justify(JustifyContent.SPACE_BETWEEN).children(
                                text("Slider & RangeSlider").small().semibold().secondary(),
                                badge(() -> Math.round(s.sliderVal().get()) + "% | [" + Math.round(s.rangeLow().get()) + "-" + Math.round(s.rangeHigh().get()) + "]").primary()
                        ),
                        slider(s.sliderVal(), 0f, 100f, 1f).id("demo-slider"),
                        rangeSlider(s.rangeLow(), s.rangeHigh(), 0f, 100f).id("demo-range")
                ),
                row().gap(16f).align(AlignItems.START).children(
                        column().gap(6f).children(
                                text(() -> "Rating (" + s.ratingVal().get() + "/5)").small().semibold().secondary(),
                                rating(s.ratingVal(), 5).id("demo-rating")
                        ),
                        column().gap(6f).children(
                                text(() -> "DatePicker (" + s.pickedDate().get() + ")").small().semibold().secondary(),
                                datePicker(s.pickedDate()).id("demo-date")
                        )
                )
        );

        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.forms.title", "sec.forms.sub", "15 Controls"),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(leftCol, rightCol)
        );
    }

    // 4. Layout & Surfaces
    static UiNode layoutPage(DemoState s) {
        UiNode split = splitPane(
                box().widthFill().heightFill().padding(16).radius(10f).background(Theme::surfaceMuted)
                        .border(Theme::border, 1f).gap(8f).children(
                                text("Left Pane").heading(),
                                text("Drag the center divider handle horizontally to resize both panes in real time.").small().secondary()
                        ),
                box().widthFill().heightFill().padding(16).radius(10f).background(Theme::surface)
                        .border(Theme::border, 1f).gap(8f).children(
                                text("Right Pane").heading(),
                                text("Flexbox children re-measure and re-arrange immediately on every drag event.").small().secondary()
                        ),
                0.42f
        ).height(170f).id("demo-split");

        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.layout.title", "sec.layout.sub", "7 Containers"),
                card().widthFill().gap(12f).children(
                        text("Interactive SplitPane").heading(),
                        divider(),
                        split
                ),
                card().widthFill().gap(10f).children(
                        text("Accordion Disclosure Sections").heading(),
                        divider(),
                        accordion("1. How does Idle: Zero Frames work?",
                                text("When no Signal changes and no animation runs, FrameScheduler stops requesting frames and Win32 GetMessageW sleeps at 0% CPU.").secondary(),
                                true).id("demo-acc-1"),
                        accordion("2. How are OS APIs called without JNI?",
                                text("MyJava uses JDK 25 finalized java.lang.foreign (FFM) Linker downcalls and upcallStubs for Win32, Direct3D 11, Direct2D, DirectWrite, Cocoa/Metal, and XCB/Vulkan.").secondary(),
                                false).id("demo-acc-2")
                )
        );
    }

    // 5. Display & Media
    static UiNode displayPage(DemoState s) {
        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.display.title", "sec.display.sub", "10 Widgets"),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(
                        card().flexGrow(1f).gap(14f).children(
                                text("Avatars, Badges, Tags & Chips").heading(),
                                divider(),
                                row().gap(14f).align(AlignItems.CENTER).children(
                                        avatar("CM").size(44f).status(Avatar.Status.ONLINE),
                                        avatar("AJ").size(44f).color(Color.hex("#4F46E5")).status(Avatar.Status.BUSY),
                                        avatar("YT").size(44f).color(Color.hex("#059669")).status(Avatar.Status.AWAY)
                                ),
                                row().gap(8f).children(
                                        badge("Neutral"), badge("Primary").primary(), badge("Success").success(),
                                        badge("Warning").warning(), badge("Danger").danger()
                                ),
                                row().gap(8f).children(
                                        tag("Closable Tag").onClose(() -> s.toastHost().push("Tag", "Removed tag", Alert.Tone.INFO)),
                                        chip("Java 25", s.chipJava()).id("demo-chip-java"),
                                        chip("GPU Native", s.chipGpu()),
                                        chip("Zero JNI", s.chipFfm())
                                )
                        ),
                        card().flexGrow(1f).gap(12f).children(
                                text("Skeleton & EmptyState").heading(),
                                divider(),
                                row().gap(12f).align(AlignItems.CENTER).children(
                                        skeleton(42, 42).circle(),
                                        column().flexGrow(1f).gap(8f).children(
                                                skeleton(0, 14),
                                                skeleton(180, 12)
                                        )
                                ),
                                emptyState(Icon.Kind.FOLDER, "No Drafts Yet", "Create a new native desktop window to begin.",
                                        button("Create Project").primary().compact().onClick(() ->
                                                s.toastHost().push("Project", "Initialized new MyJava workspace", Alert.Tone.SUCCESS)))
                        )
                ),
                codeBlock("java", """
                        MyJavaApp.create("MyJava Studio", 1220, 800)
                            .customTitleBar(true)
                            .theme(themeManager::current)
                            .root(host -> sidebarLayout(host))
                            .run();""")
        );
    }

    // 6. Data & Charts
    static UiNode dataPage(DemoState s) {
        List<TreeView.TreeNode> treeRoots = List.of(
                TreeView.TreeNode.folder("root", "myjava-parent",
                        TreeView.TreeNode.folder("gfx", "myjava-gfx",
                                TreeView.TreeNode.leaf("scene", "Scene.java"),
                                TreeView.TreeNode.leaf("cpu", "CpuRasterizer.java")),
                        TreeView.TreeNode.folder("platform", "myjava-platform",
                                TreeView.TreeNode.leaf("win32", "D3D11GpuSurface.java"),
                                TreeView.TreeNode.leaf("macos", "MetalGpuSurface.java"),
                                TreeView.TreeNode.leaf("linux", "VulkanGpuSurface.java")),
                        TreeView.TreeNode.leaf("ui", "Ui.java (55+ widgets)")
                )
        );

        UiNode dataTable = table(List.of(
                new Table.Column<>("Subsystem", 2.0f, ServiceRow::name),
                new Table.Column<>("Bridge", 1.2f, ServiceRow::backend),
                new Table.Column<>("Frame Cost", 1.0f, ServiceRow::latency),
                new Table.Column<>("Status", 0.9f, ServiceRow::status)
        ), TABLE_DATA, s.tableSel()).height(215f).id("demo-table");

        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.data.title", "sec.data.sub", "6 Widgets"),
                card().widthFill().gap(10f).children(
                        row().widthFill().justify(JustifyContent.SPACE_BETWEEN).align(AlignItems.CENTER).children(
                                text("Sortable Data Table (click any header to sort)").heading(),
                                badge(() -> "Row #" + (s.tableSel().get() + 1)).primary()
                        ),
                        dataTable
                ),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(
                        card().flexGrow(1f).gap(10f).children(
                                text(() -> "TreeView (" + s.treeSel().get() + ")").heading(),
                                treeView(treeRoots, s.treeSel()).height(220f).id("demo-tree")
                        ),
                        card().flexGrow(1.2f).gap(10f).children(
                                text("Virtualized ListView (200 Items)").heading(),
                                listView(LIST_DATA, s.listSel(), CatalogItem::title, CatalogItem::metric)
                                        .height(220f).id("demo-listview")
                        )
                ),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(
                        card().flexGrow(1.2f).gap(10f).children(
                                row().widthFill().justify(JustifyContent.SPACE_BETWEEN).align(AlignItems.CENTER).children(
                                        text("BarChart & Sparkline (Vector GPU)").heading(),
                                        sparkline(List.of(18f, 24f, 21f, 35f, 42f, 39f, 54f, 62f))
                                ),
                                barChart(List.of(
                                        new BarChart.Datum("GFX", 28),
                                        new BarChart.Datum("A11y", 14),
                                        new BarChart.Datum("FFM", 46),
                                        new BarChart.Datum("UI", 83),
                                        new BarChart.Datum("Test", 22)
                                )).height(155f)
                        ),
                        card().flexGrow(1f).gap(10f).children(
                                text("Timeline").heading(),
                                timeline(List.of(
                                        new Timeline.Item("FFM Core Ready", "Win32 + D3D11 + DirectWrite", "v0.1", Badge.Variant.SUCCESS),
                                        new Timeline.Item("55+ Components", "Full UI library & i18n", "v0.2", Badge.Variant.PRIMARY),
                                        new Timeline.Item("Cross-Platform", "macOS Metal & Linux Vulkan", "v0.3", Badge.Variant.WARNING)
                                ))
                        )
                )
        );
    }

    // 7. Navigation
    static UiNode navigationPage(DemoState s) {
        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.navigation.title", "sec.navigation.sub", "5 Widgets"),
                card().widthFill().gap(14f).children(
                        text("Tabs & Breadcrumb").heading(),
                        divider(),
                        breadcrumb(List.of("MyJava", "Components", "Navigation", "Preview"),
                                idx -> s.status().set("Breadcrumb clicked #" + idx)),
                        tabs(s.innerTab(), List.of("Overview", "API Props", "Accessibility", "Source")).id("demo-inner-tabs"),
                        text(() -> "Active tab index: " + s.innerTab().get()).small().muted()
                ),
                card().widthFill().gap(14f).children(
                        text("Stepper Wizard (click steps to advance)").heading(),
                        divider(),
                        stepper(List.of("Configure", "Compile FFM", "Headless Test", "Package EXE"), s.stepIdx()).id("demo-stepper"),
                        row().gap(10f).children(
                                button(I18n.t("ui.prev")).secondary().onClick(() -> s.stepIdx().update(v -> Math.max(0, v - 1))),
                                button(I18n.t("ui.next")).primary().onClick(() -> s.stepIdx().update(v -> Math.min(3, v + 1)))
                        )
                ),
                card().widthFill().gap(14f).children(
                        text("Pagination").heading(),
                        divider(),
                        pagination(s.pageNum(), 6)
                )
        );
    }

    // 8. Feedback, Overlays & Live Diagnostics
    static UiNode feedbackPage(UiHost host, DemoState s) {
        return column().widthFill().padding(22, 26).gap(18f).children(
                pageHeader("sec.feedback.title", "sec.feedback.sub", "10 Widgets"),
                card().widthFill().gap(10f).children(
                        text("Alerts").heading(),
                        alert(Alert.Tone.INFO, "Zero-Frame Idle Enabled", "The Win32 event loop sleeps on GetMessageW when no UI changes occur."),
                        alert(Alert.Tone.SUCCESS, "GPU Hardware Acceleration Active", "Direct3D 11 + Direct2D 1.1 + DirectWrite ClearType online."),
                        alert(Alert.Tone.WARNING, "Memory Budget Active", "SerialGC + CompactObjectHeaders keep heap footprint minimal."),
                        alert(Alert.Tone.DANGER, "Destructive Action Guard", "Confirm inside a modal Dialog before resetting configuration.")
                ),
                row().widthFill().gap(18f).align(AlignItems.STRETCH).children(
                        card().flexGrow(1f).gap(14f).children(
                                text("Overlays: Dialog, Drawer, Toast, Popover, Tooltip").heading(),
                                divider(),
                                row().gap(10f).align(AlignItems.CENTER).children(
                                        button(I18n.t("action.openDialog")).primary().id("btn-open-dialog").onClick(() -> s.dialogOpen().set(true)),
                                        button(I18n.t("action.openDrawer")).secondary().id("btn-open-drawer").onClick(() -> s.drawerOpen().set(true)),
                                        button(I18n.t("action.pushToast")).secondary().id("btn-push-toast").onClick(() ->
                                                s.toastHost().push("Build Complete", "Packaged native MyJava executable", Alert.Tone.SUCCESS))
                                ),
                                row().gap(12f).align(AlignItems.CENTER).children(
                                        popover("Open Popover", column().gap(6f).children(
                                                text("Floating Popover").semibold(),
                                                text("Rendered in UiHost overlay layer without clipping.").small().secondary()
                                        )).id("demo-popover"),
                                        tooltip("Pure Java 25 FFM GPU Tooltip", button("Hover Tooltip").ghost()),
                                        button(I18n.t("action.openCmd")).ghost().onClick(() -> s.cmdOpen().set(true))
                                )
                        ),
                        card().flexGrow(1f).gap(14f).children(
                                text("ProgressBar, CircularProgress & Spinner").heading(),
                                divider(),
                                progressBar(() -> s.sliderVal().get() / 100f).barHeight(10f),
                                row().gap(24f).align(AlignItems.CENTER).children(
                                        circularProgress(() -> s.sliderVal().get() / 100f, 68f),
                                        circularProgress(() -> 0.92f, 68f),
                                        row().gap(10f).align(AlignItems.CENTER).children(
                                                spinner(26f),
                                                text(I18n.t("ui.loading")).small().secondary()
                                        )
                                )
                        )
                ),
                card().widthFill().gap(10f).children(
                        row().widthFill().justify(JustifyContent.SPACE_BETWEEN).align(AlignItems.CENTER).children(
                                text("Live Accessibility Tree & Runtime Snapshot").heading(),
                                badge(() -> host.a11yTree().nodeCount() + " A11y Nodes").success()
                        ),
                        box().widthFill().padding(12).radius(8f).background(Theme::surfaceMuted).child(
                                text(() -> {
                                    List<String> lines = host.a11yTree().formatOutline();
                                    int lim = Math.min(lines.size(), 14);
                                    return String.join("\n", lines.subList(0, lim));
                                }).mono().small()
                        )
                )
        );
    }
}
