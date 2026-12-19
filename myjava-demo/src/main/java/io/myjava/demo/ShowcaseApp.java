package io.myjava.demo;

import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.ui.components.Badge;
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
 * MyJava Studio — Bilingual (中文 / English) native desktop showcase demonstrating 22+ UI components,
 * custom frameless TitleBar, Light/Dark themes, Flexbox layout, Focus/Keymap, Accessibility Tree,
 * and Idle: zero frames.
 */
public final class ShowcaseApp {

    public record ModuleEntry(String titleZh, String titleEn, String catZh, String catEn, String metric) {}

    public static void main(String[] args) {
        buildApp().run();
    }

    public static MyJavaApp buildApp() {
        Signal<Boolean> zhLang = Signal.of(true); // Default to Chinese (中文优先)
        Signal<Boolean> darkMode = Signal.of(false);
        Signal<Integer> activeTab = Signal.of(0);
        Signal<Integer> clicks = Signal.of(0);
        Signal<String> userName = Signal.of("陈明");
        Signal<String> apiToken = Signal.of("mj_live_9f4e2a8c");
        Signal<String> notes = Signal.of("基于纯 Java 25 FFM 构建。\n零 JNI、无 WebView、静置零帧渲染。");
        Signal<Boolean> hwAccel = Signal.of(true);
        Signal<Boolean> clearType = Signal.of(true);
        Signal<Boolean> zeroIdle = Signal.of(true);
        Signal<String> profile = Signal.of("桌面标准");
        Signal<String> backendChoice = Signal.of("Direct3D 11 + Direct2D");
        Signal<Float> progress = Signal.of(68f);
        Signal<Boolean> dialogOpen = Signal.of(false);
        Signal<String> statusBanner = Signal.of("就绪 — 点击任意控件交互，按 Ctrl+D 切换主题，按 Ctrl+L 切换中英文。");
        Signal<Integer> selectedItem = Signal.of(0);

        List<ModuleEntry> catalog = IntStream.rangeClosed(1, 200)
                .mapToObj(i -> new ModuleEntry(
                        String.format("模块 #%03d — %s", i, sampleNameZh(i)),
                        String.format("Component #%03d — %s", i, sampleNameEn(i)),
                        sampleCatZh(i),
                        sampleCatEn(i),
                        String.format("%.2f ms", 0.12 + (i % 9) * 0.04)
                ))
                .toList();

        return MyJavaApp.create("MyJava Studio — 纯 Java 25 原生 GPU 桌面框架", 1180, 780)
                .minSize(860, 560)
                .customTitleBar(true)
                .theme(() -> darkMode.get() ? Theme.dark() : Theme.light())
                .shortcut("Ctrl+D", "切换浅色/深色主题 · Toggle Theme", () -> darkMode.update(v -> !v))
                .shortcut("Ctrl+L", "切换中英文 · Switch Language", () -> toggleLang(zhLang, statusBanner))
                .shortcut("Ctrl+1", "组件画廊 · Components", () -> activeTab.set(0))
                .shortcut("Ctrl+2", "布局与列表 · Layout & List", () -> activeTab.set(1))
                .shortcut("Ctrl+3", "架构检视 · Inspector", () -> activeTab.set(2))
                .root(host -> dynamic(zhLang::get, isZh -> {
                    host.window().setTitle(isZh
                            ? "MyJava Studio — 纯 Java 25 原生 GPU 桌面框架"
                            : "MyJava Studio — Pure Java 25 GPU Desktop Framework");
                    return buildRoot(
                            host, isZh, zhLang, darkMode, activeTab, clicks, userName, apiToken, notes,
                            hwAccel, clearType, zeroIdle, profile, backendChoice, progress,
                            dialogOpen, statusBanner, catalog, selectedItem
                    );
                }).widthFill().heightFill());
    }

    private static void toggleLang(Signal<Boolean> zhLang, Signal<String> statusBanner) {
        boolean nextZh = !Boolean.TRUE.equals(zhLang.peek());
        zhLang.set(nextZh);
        statusBanner.set(nextZh
                ? "已切换为中文界面（快捷键 Ctrl+L）"
                : "Switched to English UI (shortcut Ctrl+L)");
    }

    private static UiNode buildRoot(
            UiHost host,
            boolean zh,
            Signal<Boolean> zhLang,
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
        // Custom Frameless Top Action Bar
        UiNode leftBrand = row().gap(10).align(AlignItems.CENTER).children(
                brandLogo(30),
                column().gap(0).children(
                        text("MyJava Studio").semibold().size(15f),
                        text(zh ? "Java 25 FFM · 原生 GPU" : "Java 25 FFM · GPU-Native").small().muted()
                )
        );

        UiNode centerNav = tabs(activeTab, zh
                ? List.of("组件画廊", "布局与列表", "架构检视")
                : List.of("Components", "Layout & List", "Inspector")
        ).id("main-tabs");

        UiNode rightActions = row().gap(8).align(AlignItems.CENTER).children(
                button(zh ? "EN" : "中文").ghost().compact().id("btn-lang")
                        .onClick(() -> toggleLang(zhLang, statusBanner)),
                badge(() -> host.window().isGpuAccelerated() ? "GPU · D3D11" : (zh ? "CPU 模式" : "CPU Mode"))
                        .variant(host.window().isGpuAccelerated()
                                ? Badge.Variant.SUCCESS
                                : Badge.Variant.WARNING),
                badge(() -> (zh ? "渲染帧: " : "Frames: ") + host.scheduler().renderedFrameCount())
                        .primary().id("frame-badge"),
                toggleSwitch(darkMode, zh ? "深色" : "Dark").id("theme-switch")
        );

        UiNode header = titleBar(leftBrand, centerNav, rightActions).id("custom-titlebar");

        // Reactive Tab Body
        UiNode tabBody = dynamic(activeTab::get, idx -> switch (idx) {
            case 1 -> buildLayoutTab(zh, catalog, selectedItem);
            case 2 -> buildInspectorTab(zh, host);
            default -> buildComponentsTab(
                    zh, clicks, userName, apiToken, notes,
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
                        badge(zh ? "静置: 0 帧" : "Idle: 0 frames").success(),
                        text(statusBanner::get).small().secondary().id("status-text"),
                        spacer(),
                        text(() -> host.window().rendererName()).small().muted()
                );

        UiNode shell = column()
                .widthFill().heightFill()
                .children(header, tabBody, statusBar);

        UiNode modal = dialog(
                dialogOpen,
                zh ? "构建配置摘要" : "Build Configuration Summary",
                column().gap(10).children(
                        text(() -> (zh ? "开发者：" : "Developer: ") + userName.get()).semibold(),
                        text(() -> (zh ? "图形后端：" : "Backend: ") + backendChoice.get()
                                + (zh ? "  |  密度配置：" : "  |  Profile: ") + profile.get()).secondary(),
                        text(() -> (zh ? "构建就绪度：" : "Build Readiness: ") + Math.round(progress.get()) + "%"
                                + (zh ? "  |  点击次数：" : "  |  Clicks: ") + clicks.get()).secondary(),
                        text(zh ? "按 Escape 键或点击遮罩区域即可关闭此模态对话框。"
                                : "Press Escape or click outside to dismiss this modal dialog.").small().muted()
                ),
                button(zh ? "取消" : "Cancel").ghost().onClick(() -> dialogOpen.set(false)),
                button(zh ? "确认构建" : "Confirm Build").primary().onClick(() -> {
                    statusBanner.set(zh
                            ? "已确认 " + userName.peek() + " 的原生构建任务（" + backendChoice.peek() + "）"
                            : "Confirmed native build for " + userName.peek() + " (" + backendChoice.peek() + ")");
                    dialogOpen.set(false);
                })
        ).id("summary-dialog");

        return stack().widthFill().heightFill().children(shell, modal);
    }

    private static UiNode buildComponentsTab(
            boolean zh,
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
        UiNode hero = box()
                .widthFill()
                .padding(22, 26)
                .radius(14f)
                .gap(14)
                .gradient(t -> t.isDark()
                        ? LinearGradient.diagonal(Color.hex("#1B2542"), Color.hex("#271F4A"))
                        : LinearGradient.diagonal(Color.hex("#FFF5F6"), Color.hex("#F5F3FF")))
                .border(t -> t.primary().withAlpha(0.22f), 1f)
                .shadow(Theme::shadowSm)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                column().gap(4).children(
                                        text(() -> {
                                            String fallback = zh ? "开发者" : "Developer";
                                            String n = userName.get().isEmpty() ? fallback : userName.get();
                                            return zh ? "欢迎回来，" + n : "Welcome back, " + n;
                                        }).title(),
                                        text(zh
                                                ? "纯 Java 25 声明式原生桌面 UI，保留场景图、DirectWrite ClearType 文本排版与静置零帧调度。"
                                                : "Pure Java 25 declarative UI with retained scene graph, DirectWrite ClearType text, and zero-frame idle."
                                        ).secondary()
                                ),
                                badge(() -> (zh ? "点击: " : "Clicks: ") + clicks.get()).primary().id("click-badge")
                        ),
                        row().gap(10).align(AlignItems.CENTER).children(
                                button(zh ? "主操作按钮" : "Primary Action").primary().id("btn-primary").onClick(() -> {
                                    clicks.update(v -> v + 1);
                                    statusBanner.set(zh
                                            ? "主操作按钮已点击（累计 " + clicks.peek() + " 次）"
                                            : "Primary button clicked (" + clicks.peek() + " times)");
                                }),
                                button(zh ? "次要按钮" : "Secondary").secondary().onClick(() -> {
                                    clicks.update(v -> v + 1);
                                    statusBanner.set(zh ? "已触发次要操作" : "Secondary action triggered");
                                }),
                                button(zh ? "幽灵按钮" : "Ghost").ghost().onClick(() ->
                                        statusBanner.set(zh ? "已触发幽灵操作" : "Ghost action triggered")),
                                button(zh ? "重置计数" : "Danger").danger().onClick(() -> {
                                    clicks.set(0);
                                    statusBanner.set(zh ? "计数器已归零" : "Counter reset to 0");
                                }),
                                button(zh ? "禁用态" : "Disabled").secondary().disabled(true),
                                spacer(),
                                button(zh ? "打开模态弹窗" : "Launch Modal Dialog").primary().id("btn-dialog")
                                        .onClick(() -> dialogOpen.set(true))
                        )
                );

        UiNode formCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(zh ? "输入与文本编辑" : "Inputs & Text Editing").heading(),
                                badge(zh ? "输入法 · 剪贴板" : "IME · Clipboard").primary()
                        ),
                        divider(),
                        column().gap(6).children(
                                text(zh ? "显示名称（与顶部欢迎语实时联动）" : "Display Name (live-synced with header)").small().semibold().secondary(),
                                textInput(userName)
                                        .id("input-name")
                                        .placeholder(zh ? "请输入显示名称..." : "Enter your name...")
                                        .onSubmit(val -> statusBanner.set((zh ? "已提交名称：" : "Submitted name: ") + val))
                        ),
                        column().gap(6).children(
                                text(zh ? "访问令牌（密码掩码输入）" : "Access Token (masked password input)").small().semibold().secondary(),
                                textInput(apiToken)
                                        .id("input-token")
                                        .password(true)
                                        .placeholder(zh ? "请输入访问令牌..." : "Enter secret token...")
                        ),
                        column().gap(6).children(
                                row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                        text(zh ? "发布说明（多行 TextArea）" : "Release Notes (multi-line TextArea)").small().semibold().secondary(),
                                        text(() -> notes.get().length() + (zh ? " 字符" : " chars")).small().muted()
                                ),
                                textArea(notes)
                                        .id("input-notes")
                                        .height(104f)
                                        .placeholder(zh ? "输入多行发布说明..." : "Write multi-line release notes...")
                        ),
                        row().gap(10).justify(JustifyContent.END).children(
                                button(zh ? "清空备注" : "Clear Notes").ghost().onClick(() -> notes.set("")),
                                button(zh ? "保存配置" : "Save Profile").primary().onClick(() ->
                                        statusBanner.set((zh ? "已保存开发者配置：" : "Saved profile for ") + userName.peek()))
                        )
                );

        List<String> radioOpts = zh
                ? List.of("桌面标准", "紧凑模式", "高分屏")
                : List.of("Desktop", "Compact", "High-DPI");

        UiNode controlsCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(zh ? "选择、开关与进度" : "Selection, Toggles & Meters").heading(),
                                badge(zh ? "Signal 响应式" : "Reactive Signals").success()
                        ),
                        divider(),
                        column().gap(8).children(
                                text(zh ? "渲染引擎选项" : "Rendering Options").small().semibold().secondary(),
                                checkbox(hwAccel, zh ? "硬件 GPU 加速（Direct3D 11）" : "Hardware GPU Acceleration (Direct3D 11)").id("cb-hw"),
                                checkbox(clearType, zh ? "DirectWrite 亚像素 ClearType 字体排版" : "DirectWrite Subpixel ClearType Shaping"),
                                toggleSwitch(zeroIdle, zh ? "启用静置零帧按需调度" : "Enforce Idle: Zero Frames Scheduling")
                        ),
                        divider(),
                        column().gap(6).children(
                                text(zh ? "界面密度（单选组 RadioGroup）" : "Density Profile (RadioGroup)").small().semibold().secondary(),
                                radioGroup(profile, radioOpts, true)
                        ),
                        column().gap(6).children(
                                text(zh ? "图形渲染管线（浮层下拉 Select）" : "Graphics Pipeline (Select Overlay)").small().semibold().secondary(),
                                select(backendChoice, List.of(
                                        "Direct3D 11 + Direct2D",
                                        "Metal (macOS SPI)",
                                        "Vulkan (Linux SPI)",
                                        zh ? "内置纯 Java CPU 光栅化器" : "Built-in CPU Rasterizer"
                                )).id("select-backend")
                        ),
                        column().gap(8).children(
                                row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                        text(zh ? "构建进度（滑块联动进度条）" : "Build Progress (Slider -> ProgressBar)").small().semibold().secondary(),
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

    private static UiNode buildLayoutTab(boolean zh, List<ModuleEntry> catalog, Signal<Integer> selectedItem) {
        UiNode statsRow = row().widthFill().gap(16).children(
                metricCard(zh ? "静置开销" : "Idle Overhead", zh ? "0 帧" : "0 Frames",
                        zh ? "阻塞于 Win32 GetMessageW" : "Blocks on Win32 GetMessageW", Badge.Variant.SUCCESS, zh),
                metricCard(zh ? "原生桥接" : "Native Bridge", "Java 25 FFM",
                        zh ? "零 JNI / 零 C 胶水代码" : "Zero JNI / Zero C glue", Badge.Variant.PRIMARY, zh),
                metricCard(zh ? "运行时依赖" : "Runtime Deps", "0 JARs",
                        zh ? "纯 JDK 标准库实现" : "Pure JDK standard library", Badge.Variant.PRIMARY, zh),
                metricCard(zh ? "内置组件" : "UI Components", zh ? "22+ 就绪" : "22+ Ready",
                        zh ? "Flexbox + 无障碍 + 双主题" : "Flexbox + A11y + Theme", Badge.Variant.WARNING, zh)
        );

        UiNode listCard = card()
                .flexGrow(1.5f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(zh ? "视口虚拟化列表（200 项）" : "Virtualized ListView (200 Items)").heading(),
                                badge(zh ? "O(可见行) 绘制" : "O(visible) paint").success()
                        ),
                        text(zh ? "支持鼠标滚轮滚动，聚焦后可用上下方向键快速切换选中项。"
                                : "Scroll with mouse wheel or focus and navigate with Up / Down arrow keys.").small().muted(),
                        listView(catalog, selectedItem,
                                item -> zh ? item.titleZh() : item.titleEn(),
                                ModuleEntry::metric)
                                .height(360f)
                                .id("demo-listview")
                );

        UiNode detailCard = card()
                .flexGrow(1f)
                .gap(14)
                .children(
                        text(zh ? "选中项详情检视" : "Selected Item Inspector").heading(),
                        divider(),
                        badge(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            ModuleEntry e = catalog.get(idx);
                            return zh ? e.catZh() : e.catEn();
                        }).primary(),
                        text(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            ModuleEntry e = catalog.get(idx);
                            return zh ? e.titleZh() : e.titleEn();
                        }).heading(),
                        text(() -> {
                            int idx = Math.clamp(selectedItem.get(), 0, catalog.size() - 1);
                            return (zh ? "实测帧绘制耗时：" : "Measured frame cost: ") + catalog.get(idx).metric();
                        }).secondary(),
                        divider(),
                        text(zh ? "Flexbox 两端对齐示例" : "Flexbox Alignment Demo").small().semibold().secondary(),
                        row().widthFill().padding(12).radius(8f)
                                .background(Theme::surfaceMuted)
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .align(AlignItems.CENTER)
                                .children(
                                        badge(zh ? "起点" : "Start").primary(),
                                        badge(zh ? "居中" : "Center").success(),
                                        badge(zh ? "终点" : "End").warning()
                                ),
                        row().gap(8).children(
                                button(zh ? "上一项" : "Previous").secondary().onClick(() ->
                                        selectedItem.update(i -> Math.max(0, i - 1))),
                                button(zh ? "下一项" : "Next").primary().onClick(() ->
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

    private static UiNode buildInspectorTab(boolean zh, UiHost host) {
        UiNode diagCard = card()
                .flexGrow(1f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(zh ? "实时运行时诊断" : "Live Runtime Diagnostics").heading(),
                                badge(zh ? "保留场景图" : "Retained Scene").primary()
                        ),
                        divider(),
                        kvRow(zh ? "图形渲染后端" : "Graphics Backend", () -> host.window().rendererName()),
                        kvRow(zh ? "GPU 硬件加速" : "GPU Accelerated", () -> host.window().isGpuAccelerated()
                                ? (zh ? "已启用（硬件 Direct3D 11）" : "Yes (Hardware D3D11)")
                                : (zh ? "否（内置 CPU 光栅化器）" : "No (CPU Rasterizer)")),
                        kvRow(zh ? "窗口逻辑尺寸" : "Window Logical Size", () -> String.format("%.0f x %.0f @ %.0f%% DPI",
                                host.window().logicalSize().width(),
                                host.window().logicalSize().height(),
                                host.window().dpiScale() * 100f)),
                        kvRow(zh ? "累计渲染帧数" : "Total Frames Rendered", () -> String.valueOf(host.scheduler().renderedFrameCount())),
                        kvRow(zh ? "最近一帧耗时" : "Last Scene Paint Time", () -> String.format("%.3f ms", host.scene().lastPaintMillis())),
                        kvRow(zh ? "无障碍节点数" : "A11y Tree Node Count", () -> String.valueOf(host.a11yTree().nodeCount())),
                        divider(),
                        text(zh ? "已注册全局快捷键" : "Registered Global Keymap").small().semibold().secondary(),
                        buildKeymapList(host.keymap())
                );

        UiNode a11yCard = card()
                .flexGrow(1.3f)
                .gap(12)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(zh ? "无障碍树实时快照" : "Accessibility Tree Snapshot").heading(),
                                badge("Windows UIA · A11y").success()
                        ),
                        text(zh ? "每次提交帧自动通过 A11yTreeDiff 增量同步至系统辅助技术接口。"
                                : "Updated incrementally via A11yTreeDiff on every committed frame.").small().muted(),
                        divider(),
                        box().widthFill().padding(14).radius(8f)
                                .background(Theme::surfaceMuted)
                                .child(text(() -> {
                                    List<String> lines = host.a11yTree().formatOutline();
                                    int limit = Math.min(lines.size(), 22);
                                    String joined = String.join("\n", lines.subList(0, limit));
                                    if (lines.size() > limit) {
                                        joined += "\n... (+" + (lines.size() - limit) + (zh ? " 更多节点)" : " more nodes)");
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

    private static UiNode metricCard(String label, String value, String sub, Badge.Variant v, boolean zh) {
        return card()
                .flexGrow(1f)
                .padding(16)
                .gap(6)
                .children(
                        row().align(AlignItems.CENTER).justify(JustifyContent.SPACE_BETWEEN).children(
                                text(label).small().muted(),
                                badge(v == Badge.Variant.SUCCESS ? (zh ? "运行中" : "LIVE") : (zh ? "核心" : "CORE")).variant(v)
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

    private static String sampleNameZh(int i) {
        String[] names = {
                "保留场景节点", "DirectWrite 文本排版", "SDF 抗锯齿圆角卡片",
                "Flexbox 弹性行容器", "UI Automation 桥接节点", "Signal 细粒度响应式",
                "焦点高亮环叠加层", "DXGI Flip 交换链缓冲"
        };
        return names[(i - 1) % names.length];
    }

    private static String sampleNameEn(int i) {
        String[] names = {
                "Retained Scene Node", "DirectWrite Text Layout", "SDF Rounded Card",
                "Flexbox Row Container", "UI Automation Node", "Reactive Signal Binding",
                "Focus Ring Overlay", "SwapChain Flip Buffer"
        };
        return names[(i - 1) % names.length];
    }

    private static String sampleCatZh(int i) {
        String[] cats = {"图形内核", "平台 FFM", "界面布局", "无障碍树"};
        return cats[(i - 1) % cats.length];
    }

    private static String sampleCatEn(int i) {
        String[] cats = {"GFX Kernel", "Platform FFM", "UI Layout", "Accessibility"};
        return cats[(i - 1) % cats.length];
    }

    private ShowcaseApp() {}
}
