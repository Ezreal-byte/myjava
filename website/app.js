let currentLang = "zh";

const I18N = {
  zh: {
    "nav.arch": "架构设计",
    "nav.playground": "代码体验",
    "nav.components": "组件库",
    "nav.compare": "方案对比",
    "nav.quickstart": "快速开始",
    "nav.cta": "开始使用",
    "pill.java": "纯 Java 优先",
    "pill.gpu": "原生 GPU 渲染",
    "pill.noweb": "无 WebView",
    "pill.zero": "零 JNI · 0 外部依赖",
    "hero.title": "纯 Java 原生 GPU<br />桌面端开发框架",
    "hero.subtitle": "基于 <strong>JDK 25 正式版 FFM API</strong>，无需一行 C 代码与 JNI 胶水，直接调用系统底层窗口与图形接口。内置保留场景图、自定义顶部操作栏、DirectWrite ClearType 文本排版、<strong>静置零帧</strong>、原生无障碍树与免窗口 JUnit 5 测试。",
    "hero.ctaDemo": "运行演示应用",
    "hero.ctaArch": "查看分层架构",
    "common.copy": "复制",
    "common.copied": "已复制 ✓",
    "showcase.meta": "Windows 11 实机渲染截图 · 左侧导航 UI 组件库 Studio · Win32 + Direct3D 11 + Direct2D + DirectWrite",
    "shot.overview": "概览与主题",
    "shot.forms": "表单与日历",
    "shot.dark": "暗黑 · EN",
    "metric.idle.k": "静置渲染开销",
    "metric.idle.v": "0 帧",
    "metric.idle.s": "阻塞于系统事件循环，静置 0% CPU",
    "metric.mem.k": "实测私有内存",
    "metric.mem.s": "较基线降 86.8% · 活跃堆仅 ~3.8 MB",
    "metric.deps.k": "核心运行时依赖",
    "metric.deps.s": "Java 25 FFM 直调 Win32/macOS/Linux",
    "metric.ui.k": "原生组件与打包",
    "metric.ui.v": "55+ 组件",
    "metric.ui.s": "三语 i18n · 6 主题 · 一键 .exe / Setup",
    "arch.eyebrow": "分层架构",
    "arch.title": "MyJava 框架架构",
    "arch.desc": "点击下方任意模块查看对应的 Maven 子模块与核心源码类：上层纯 Java 声明式 UI，中层保留场景图与无障碍树，底层零 JNI 直调三平台系统 API。",
    "arch.colApp": "你的应用层",
    "arch.nodeApp": "Java 桌面应用",
    "arch.tagUi": "ui · 55+ 原生组件",
    "arch.tagTheme": "i18n · 6 主题 · 焦点 · 顶栏",
    "arch.nodeTest": "mvn test 自动化测试",
    "arch.tagNoWin": "无需打开窗口",
    "arch.arrowLeft": "纯 Java<br />声明 UI",
    "arch.nodeGfx": "gfx 图形内核",
    "arch.tagCanvas": "矢量画布",
    "arch.tagScene": "保留场景图",
    "arch.tagText": "文本排版",
    "arch.tagIdle": "静置零帧",
    "arch.subWin": "原生窗口",
    "arch.subWinDesc": "自定义顶栏",
    "arch.subHeadless": "无头模式",
    "arch.subCpu": "CPU 光栅化",
    "arch.subCpuDesc": "SDF 软件渲染",
    "arch.nodeA11y": "无障碍语义树",
    "arch.arrowRight": "直调系统<br />原生 API",
    "arch.colOs": "操作系统后端",
    "arch.nodeWin": "Windows（已完整实现）",
    "arch.nodeMac": "macOS（FFM 后端已实现）",
    "arch.nodeLinux": "Linux（FFM 后端已实现）",
    "arch.nodeNoGpu": "无 GPU 降级（已实现）",
    "arch.tagCpu": "内置纯 Java CPU 光栅化器",
    "arch.coreFiles": "核心实现类",
    "tool.ui": "流畅 Java 声明式 DSL",
    "tool.plat": "零 JNI FFM 三平台",
    "tool.test": "免窗口 JUnit 5 驱动",
    "tool.pkg": "一键 .exe / Setup / .dmg / .deb",
    "play.eyebrow": "声明式 JAVA DSL",
    "play.title": "像写现代原生代码一样构建桌面界面",
    "play.desc": "没有 XML 模板，没有 CSS 运行时开销。类型安全、IDE 全自动补全，结合细粒度 <code>Signal&lt;T&gt;</code> 按需驱动单帧重绘。",
    "play.tab.titlebar": "自定义顶部栏",
    "play.tab.counter": "Signal 响应式",
    "play.tab.form": "表单与输入",
    "play.tab.test": "免窗口测试",
    "sim.title": "静置零帧（Idle: 0 frames）交互模拟器",
    "sim.tip": "操作下方控件，每次状态改变仅触发 <strong>1 帧</strong> 重绘；停止操作后帧数立即静止。",
    "sim.nameLabel": "显示名称 (<code>Signal&lt;String&gt;</code>)",
    "sim.inc": "主按钮 (+1)",
    "sim.reset": "重置",
    "sim.sliderLabel": "构建进度 (<code>Slider → ProgressBar</code>)",
    "sim.footer": "事件循环状态：<strong>静置休眠（0% CPU · 0 GPU 帧）</strong>",
    "comp.eyebrow": "内置组件生态",
    "comp.title": "55+ 现代原生自绘组件",
    "comp.desc": "覆盖自定义顶栏、左侧导航、完整表单与日历、数据表格、树形目录、矢量图表、抽屉与全局命令面板。",
    "comp.f.all": "全部组件 (55+)",
    "comp.f.chrome": "窗口与品牌",
    "comp.f.input": "表单与高级输入",
    "comp.f.layout": "布局与展示",
    "comp.f.data": "数据与图表",
    "comp.f.nav": "导航与弹层",
    "cmp.eyebrow": "技术定位对比",
    "cmp.title": "纯 Java 桌面框架的现代演进",
    "cmp.desc": "对比 WebView/Electron 封装与传统 Swing/JavaFX，MyJava 追求更薄的系统抽象、更低内存与零静置开销。",
    "cmp.h.dim": "对比维度",
    "qs.eyebrow": "快速上手",
    "qs.title": "三条命令完成测试、运行与打包",
    "qs.desc": "仅需 <strong>JDK 25 LTS</strong> 与 <strong>Maven</strong>，无需额外安装 C/C++ 工具链。",
    "qs.s1": "运行全部 7 模块免窗口测试与 Windows FFM 实机冒烟测试",
    "qs.s2": "启动低内存 55+ 组件库 Studio（Direct3D 11 GPU 硬件加速）",
    "qs.s3": "一键打包 Windows 原生 .exe 启动器与 Setup.exe 安装包",
    "footer.sub": "纯 Java 25 · 原生 GPU 渲染 · 无 WebView · 零 JNI · 静置零帧"
  },
  en: {
    "nav.arch": "Architecture",
    "nav.playground": "Code & Demo",
    "nav.components": "Components",
    "nav.compare": "Compare",
    "nav.quickstart": "Quickstart",
    "nav.cta": "Get Started",
    "pill.java": "Java-first",
    "pill.gpu": "GPU-native",
    "pill.noweb": "No WebView",
    "pill.zero": "Zero JNI · 0 Runtime Deps",
    "hero.title": "Pure Java GPU-Native<br />Desktop UI Framework",
    "hero.subtitle": "Powered by finalized <strong>JDK 25 FFM API</strong>, calling OS windowing and GPU graphics directly with zero C glue. Features retained scene graph, custom frameless TitleBar, DirectWrite ClearType shaping, <strong>Idle: zero frames</strong>, Accessibility Tree, and no-window JUnit 5 testing.",
    "hero.ctaDemo": "Run Showcase Demo",
    "hero.ctaArch": "Explore Architecture",
    "common.copy": "Copy",
    "common.copied": "Copied ✓",
    "showcase.meta": "Live Windows 11 Capture · Left-Sidebar Component Studio · Win32 + Direct3D 11 + Direct2D + DirectWrite",
    "shot.overview": "Overview & Themes",
    "shot.forms": "Forms & Calendar",
    "shot.dark": "Ocean Dark · EN",
    "metric.idle.k": "Idle Overhead",
    "metric.idle.v": "0 Frames",
    "metric.idle.s": "Blocks inside OS event loop (0% idle CPU)",
    "metric.mem.k": "Private Memory",
    "metric.mem.s": "-86.8% vs default JVM · ~3.8 MB live heap",
    "metric.deps.k": "Runtime Deps",
    "metric.deps.s": "Java 25 FFM for Win32 / macOS / Linux",
    "metric.ui.k": "Widgets & Packaging",
    "metric.ui.v": "55+ Widgets",
    "metric.ui.s": "3-locale i18n · 6 themes · .exe & Setup",
    "arch.eyebrow": "ARCHITECTURE",
    "arch.title": "MyJava Architecture",
    "arch.desc": "Click any block to inspect its Maven module and Java source classes: declarative Java UI on top, retained scene & accessibility in the core, direct zero-JNI OS APIs below.",
    "arch.colApp": "Your Application",
    "arch.nodeApp": "Java app",
    "arch.tagUi": "ui · 55+ components",
    "arch.tagTheme": "i18n · 6 Themes · Focus · TitleBar",
    "arch.nodeTest": "mvn test (JUnit 5)",
    "arch.tagNoWin": "No window needed",
    "arch.arrowLeft": "Declare<br />UI in Java",
    "arch.nodeGfx": "gfx kernel",
    "arch.tagCanvas": "Canvas",
    "arch.tagScene": "Retained scene",
    "arch.tagText": "Text shaping",
    "arch.tagIdle": "Idle: zero frames",
    "arch.subWin": "Native window",
    "arch.subWinDesc": "Custom TitleBar",
    "arch.subHeadless": "Headless",
    "arch.subCpu": "CPU Raster",
    "arch.subCpuDesc": "SDF Software",
    "arch.nodeA11y": "Accessibility tree",
    "arch.arrowRight": "Direct<br />system APIs",
    "arch.colOs": "Operating System",
    "arch.nodeWin": "Windows (Implemented)",
    "arch.nodeMac": "macOS (FFM Backend)",
    "arch.nodeLinux": "Linux (FFM Backend)",
    "arch.nodeNoGpu": "No GPU (Implemented)",
    "arch.tagCpu": "Built-in Java CPU rasterizer",
    "arch.coreFiles": "Core Implementation Classes",
    "tool.ui": "Fluent Java DSL",
    "tool.plat": "Zero-JNI 3-OS FFM",
    "tool.test": "Headless JUnit 5",
    "tool.pkg": "One-click .exe / Setup / .dmg",
    "play.eyebrow": "DECLARATIVE JAVA DSL",
    "play.title": "Build Native Desktop UIs in Plain Java",
    "play.desc": "No XML templates, no CSS parser overhead. Type-safe fluent Java API with fine-grained <code>Signal&lt;T&gt;</code> demand-driven rendering.",
    "play.tab.titlebar": "Custom TitleBar",
    "play.tab.counter": "Reactive Signals",
    "play.tab.form": "Forms & Inputs",
    "play.tab.test": "Headless Test",
    "sim.title": "Idle: zero frames Live Simulator",
    "sim.tip": "Interact below: each state change renders exactly <strong>1 frame</strong>; when you stop, frames freeze immediately.",
    "sim.nameLabel": "Display Name (<code>Signal&lt;String&gt;</code>)",
    "sim.inc": "Primary (+1)",
    "sim.reset": "Reset",
    "sim.sliderLabel": "Build Readiness (<code>Slider → ProgressBar</code>)",
    "sim.footer": "Event Loop: <strong>Idle (0% CPU · 0 GPU frames)</strong>",
    "comp.eyebrow": "BUILT-IN COMPONENTS",
    "comp.title": "55+ Modern Native-Drawn Components",
    "comp.desc": "Custom TitleBar, grouped Sidebar, rich forms & DatePicker, sortable Table, TreeView, vector BarChart, Drawer, and Ctrl+K CommandPalette.",
    "comp.f.all": "All Widgets (55+)",
    "comp.f.chrome": "Chrome & Brand",
    "comp.f.input": "Forms & Rich Inputs",
    "comp.f.layout": "Layout & Display",
    "comp.f.data": "Data & Charts",
    "comp.f.nav": "Navigation & Overlays",
    "cmp.eyebrow": "COMPARISON",
    "cmp.title": "A Modern Evolution for Java Desktop Apps",
    "cmp.desc": "Compared against WebView/Electron wrappers and legacy Swing/JavaFX, MyJava targets thin direct OS abstractions, low memory, and zero idle overhead.",
    "cmp.h.dim": "Dimension",
    "qs.eyebrow": "QUICKSTART",
    "qs.title": "Test, Run & Package in Three Commands",
    "qs.desc": "Requires only <strong>JDK 25 LTS</strong> and <strong>Maven</strong> — zero C/C++ toolchains needed.",
    "qs.s1": "Run all 7-module headless tests & Windows FFM smoke tests",
    "qs.s2": "Launch the low-memory 55+ Component Studio on Direct3D 11 GPU",
    "qs.s3": "One-click package Windows native .exe launcher & Setup.exe installer",
    "footer.sub": "Pure Java 25 · GPU-Native · No WebView · Zero JNI · Idle: zero frames"
  }
};

const ARCH_DATA = {
  ui: {
    module: "myjava-ui",
    zh: {
      title: "纯 Java 声明式 UI、Flexbox 布局与 22+ 原生组件",
      desc: "通过静态 DSL（import static io.myjava.ui.Ui.*）用纯 Java 声明界面树，内置自定义顶部操作栏 TitleBar、矢量 BrandLogo、Signal/Computed 响应式状态、Flexbox 布局、浅/深 Theme、Focus 焦点环与 Keymap 快捷键。"
    },
    en: {
      title: "Declarative Java UI, Flexbox Layout & 22+ Native Components",
      desc: "Declare full UI trees in plain Java via static DSL (import static io.myjava.ui.Ui.*). Includes custom TitleBar, vector BrandLogo, reactive Signal/Computed state, Flexbox layout, Light/Dark Theme, FocusManager, and Keymap."
    },
    files: [
      "io.myjava.ui.Ui (Static Component DSL)",
      "io.myjava.ui.components.TitleBar / BrandLogo",
      "io.myjava.ui.state.Signal / Computed",
      "io.myjava.ui.core.UiHost / MyJavaApp",
      "io.myjava.ui.input.FocusManager / Keymap"
    ]
  },
  test: {
    module: "myjava-test",
    zh: {
      title: "免窗口 Headless JUnit 5 测试驱动",
      desc: "无需打开系统窗口即可在 CI 运行端到端 UI 测试：按无障碍角色或 testId 查询组件、模拟点击/输入/快捷键/窗口最大化、断言静置零帧，并导出 CPU 像素快照。"
    },
    en: {
      title: "No-Window Headless JUnit 5 Test Harness",
      desc: "Run deterministic E2E UI tests in CI without any OS window: query by A11yRole or testId, simulate clicks/typing/shortcuts/window controls, assert Idle: zero frames, and export CPU snapshots."
    },
    files: [
      "io.myjava.test.UiTestHarness",
      "UiComponentsHeadlessTest.java",
      "ShowcaseAppTest.java (Bilingual + TitleBar E2E)"
    ]
  },
  gfx: {
    module: "myjava-gfx",
    zh: {
      title: "图形内核：Canvas、保留场景图、脏区追踪与静置零帧",
      desc: "使用 sealed interface DrawOp 将组件录制为不可变 DisplayList 缓存在 SceneNode 中。FrameScheduler 保证无状态变更与无动画时完全零重绘。"
    },
    en: {
      title: "Graphics Kernel: Canvas, Retained Scene, Damage Tracking & Zero-Frame Idle",
      desc: "Records widgets into immutable DisplayLists cached on SceneNodes with DamageTracker dirty-region culling. FrameScheduler enforces zero frames whenever the UI is idle."
    },
    files: [
      "io.myjava.gfx.canvas.Canvas / DisplayList",
      "io.myjava.gfx.scene.Scene / SceneNode / DamageTracker",
      "io.myjava.gfx.scene.FrameScheduler",
      "io.myjava.gfx.text.TextShaper / ShapedText"
    ]
  },
  window: {
    module: "myjava-platform (Win32 FFM + DWM)",
    zh: {
      title: "自定义无边框原生窗口与零 JNI 事件循环",
      desc: "基于 JDK 25 FFM 直调 Win32 与 dwmapi：WM_NCCALCSIZE 移除系统默认白条、WM_NCHITTEST 保留 8 向边缘缩放、DWM 保留 Windows 11 原生圆角阴影、HTCAPTION 支持原生拖拽与贴靠分屏，空闲阻塞 GetMessageW 达 0% CPU。"
    },
    en: {
      title: "Frameless Custom-Chrome Native Window & Zero-JNI Event Loop",
      desc: "Direct Win32 & DWM via JDK 25 FFM: WM_NCCALCSIZE removes default title bar, WM_NCHITTEST enables 8-edge resizing, DWM preserves Windows 11 rounded corners/shadows, HTCAPTION enables native Aero Snap dragging, and GetMessageW sleeps at 0% idle CPU."
    },
    files: [
      "io.myjava.platform.win32.Win32Native",
      "io.myjava.platform.win32.Win32Window",
      "io.myjava.platform.win32.Win32PlatformBackend"
    ]
  },
  headless: {
    module: "myjava-platform (Headless)",
    zh: {
      title: "无头平台后端（零窗口 CI 运行）",
      desc: "使用 HeadlessWindow 与内置 CPU 光栅化器同步驱动完整布局、渲染、窗口最大化状态与无障碍树更新，毫秒级完成自动化回归测试。"
    },
    en: {
      title: "Headless Platform Backend for Zero-Window CI",
      desc: "Synchronously drives full layout, CPU rasterization, window state, and A11y tree updates without opening any native OS window."
    },
    files: [
      "io.myjava.platform.headless.HeadlessPlatformBackend",
      "io.myjava.platform.headless.HeadlessWindow"
    ]
  },
  cpu: {
    module: "myjava-gfx (CPU) + myjava-platform (GDI)",
    zh: {
      title: "内置纯 Java SDF CPU 软件光栅化器（无 GPU 降级）",
      desc: "无 GPU 环境或指定 -Dmyjava.backend=cpu 时自动切换：纯 Java 渲染抗锯齿 SDF 圆角矩形、渐变、软阴影、裁剪栈与位图文字，通过 Win32 StretchDIBits 直接呈现。"
    },
    en: {
      title: "Built-in Pure-Java SDF CPU Rasterizer (No-GPU Fallback)",
      desc: "Activates automatically without GPU or via -Dmyjava.backend=cpu: pure Java anti-aliased SDF rounded rectangles, gradients, shadows, clipping, and text blitted via Win32 StretchDIBits."
    },
    files: [
      "io.myjava.gfx.cpu.CpuRasterizer / CpuCanvas",
      "io.myjava.gfx.cpu.PixelBuffer / BitmapFont",
      "io.myjava.platform.win32.GdiCpuSurface"
    ]
  },
  a11y: {
    module: "myjava-a11y + Win32UiaBridge",
    zh: {
      title: "跨平台无障碍树与增量 Diff 引擎",
      desc: "每帧自动同步不可变 A11yTree 并计算 A11yTreeDiff，Windows 端通过 FFM COM upcallStub 响应 WM_GETOBJECT 暴露 IRawElementProviderSimple。"
    },
    en: {
      title: "Cross-Platform Accessibility Tree & Incremental Diff Engine",
      desc: "Builds an immutable A11yTree and computes incremental A11yTreeDiffs every frame, bridged to Windows UI Automation via pure-Java FFM COM upcalls on WM_GETOBJECT."
    },
    files: [
      "io.myjava.a11y.A11yTree / A11yNode / A11yTreeDiff",
      "io.myjava.a11y.A11yBridge (SPI)",
      "io.myjava.platform.win32.Win32UiaBridge"
    ]
  },
  windows: {
    module: "myjava-platform (Windows 11 GPU)",
    zh: {
      title: "Windows Direct3D 11 + Direct2D 1.1 + DirectWrite",
      desc: "纯 Java FFM 创建硬件 ID3D11Device 与 DXGI FLIP_DISCARD 交换链，绑定 ID2D1DeviceContext 硬件加速绘制矢量与圆角，并用 DirectWrite 提供 ClearType 中文排版与精准光标命中测试。"
    },
    en: {
      title: "Windows Direct3D 11 + Direct2D 1.1 + DirectWrite Pipeline",
      desc: "Creates a hardware ID3D11Device and DXGI FLIP_DISCARD SwapChain via FFM, binds an ID2D1DeviceContext for GPU vector drawing, and uses DirectWrite for ClearType Latin/CJK shaping and hit-testing."
    },
    files: [
      "io.myjava.platform.win32.ComSupport",
      "io.myjava.platform.win32.D3D11GpuSurface",
      "io.myjava.platform.win32.D2DCanvas",
      "io.myjava.platform.win32.DirectWriteTextShaper"
    ]
  },
  macos: {
    module: "myjava-platform (macOS FFM)",
    zh: {
      title: "macOS 原生 FFM 后端（Cocoa · Metal · CoreText · NSAccessibility）",
      desc: "纯 Java 25 FFM 直调 libobjc.A.dylib（objc_msgSend）、Metal CAMetalLayer、CoreText 文本排版与 NSAccessibility 桥接，附带 .app/.dmg 一键打包脚本。"
    },
    en: {
      title: "macOS Native FFM Backend (Cocoa · Metal · CoreText · NSAccessibility)",
      desc: "Pure Java 25 FFM bindings to libobjc.A.dylib (objc_msgSend), Metal CAMetalLayer, CoreText shaping, and NSAccessibility bridge, plus .app/.dmg packaging script."
    },
    files: [
      "io.myjava.platform.macos.ObjCRuntime / CocoaWindow",
      "io.myjava.platform.macos.MetalGpuSurface",
      "io.myjava.platform.macos.CoreTextShaper / MacOsA11yBridge"
    ]
  },
  linux: {
    module: "myjava-platform (Linux FFM)",
    zh: {
      title: "Linux 原生 FFM 后端（XCB · Vulkan · Pango/Cairo · AT-SPI）",
      desc: "纯 Java 25 FFM 直调 libxcb.so.1 事件循环、libvulkan.so.1 交换链、Pango/Cairo 排版与 AT-SPI 桥接，并支持 X11 MIT-SHM / CPU 降级与 .AppImage/.deb 打包。"
    },
    en: {
      title: "Linux Native FFM Backend (XCB · Vulkan · Pango/Cairo · AT-SPI)",
      desc: "Pure Java 25 FFM bindings to libxcb.so.1 event loop, libvulkan.so.1 swapchain, Pango/Cairo shaping, and AT-SPI bridge, with CPU fallback and .AppImage/.deb packaging."
    },
    files: [
      "io.myjava.platform.linux.XcbNative / XcbWindow",
      "io.myjava.platform.linux.VulkanGpuSurface",
      "io.myjava.platform.linux.PangoTextShaper / LinuxAtSpiBridge"
    ]
  }
};

const CODE_SNIPPETS = {
  titlebar: `MyJavaApp.create("MyJava Studio", 1180, 780)
    .customTitleBar(true) // Windows 11 DWM 圆角 + 原生拖拽 + 8向缩放
    .theme(() -> darkMode.get() ? Theme.dark() : Theme.light())
    .root(host -> column().widthFill().heightFill().children(
        titleBar(
            row().gap(10).align(CENTER).children(
                brandLogo(30),
                text("MyJava Studio").semibold()
            ),
            tabs(activeTab, List.of("组件画廊", "布局与列表", "架构检视")),
            row().gap(8).children(
                badge("GPU · D3D11").success(),
                toggleSwitch(darkMode, "深色")
            )
        ),
        mainContent
    ))
    .run();`,
  counter: `import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.state.Signal;
import static io.myjava.ui.Ui.*;

public class HelloApp {
    public static void main(String[] args) {
        var count = Signal.of(0);

        MyJavaApp.create("你好 MyJava", 640, 420)
            .root(column().padding(28).gap(16).children(
                text(() -> "当前计数：" + count.get()).title(),
                row().gap(10).children(
                    button("增加 +1").primary()
                        .onClick(() -> count.update(v -> v + 1)),
                    button("重置").ghost()
                        .onClick(() -> count.set(0))
                )
            ))
            .run();
    }
}`,
  form: `var name = Signal.of("陈明");
var token = Signal.of("mj_live_9f4e2a8c");
var progress = Signal.of(68f);

card().gap(14).children(
    text("开发者配置").heading(),
    textInput(name).placeholder("请输入显示名称"),
    textInput(token).password(true),
    slider(progress, 0f, 100f, 1f),
    progressBar(() -> progress.get() / 100f)
);`,
  test: `@Test
void showcaseSupportsBilingualAndZeroIdleFrames() {
    try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
        test.assertTextPresent("欢迎回来，陈明");
        test.assertIdleZeroFrames(); // 静置 0 新增渲染帧

        test.findByTestId("btn-lang").click(); // 一键切换英文
        test.assertTextPresent("Welcome back, 陈明");

        test.findByTestId("win-maximize").click();
        assertTrue(test.window().isMaximized());
    }
}`
};

const COMPONENTS = [
  { name: "TitleBar & BrandLogo", cat: "chrome", role: "CHROME", zh: "自定义无边框顶部操作栏（DWM 圆角、拖拽、8 向缩放）与纯矢量 Prism-M Logo。", en: "Frameless custom TitleBar (DWM corners, native drag, 8-edge resize) + vector Prism-M logo.", dsl: "titleBar(left, center, right) / brandLogo(28)" },
  { name: "I18n & ThemeManager", cat: "chrome", role: "SYSTEM", zh: "UTF-8 .properties 真实国际化（中/英/日三语热切）与 6 套动态主题预设 + 自定义主色。", en: "Real UTF-8 .properties i18n (zh/en/ja live switching) + 6 ThemePresets + live accent override.", dsl: "I18n.t(\"app.title\") / themes.setPreset(ROSE)" },
  { name: "Button / IconButton / Group", cat: "input", role: "BUTTON", zh: "Primary/Secondary/Ghost/Danger 按钮、22 种矢量图标按钮、ButtonGroup 与 SegmentedControl。", en: "4 button variants, 22-primitive vector IconButton, ButtonGroup, and SegmentedControl.", dsl: "button(\"Save\").primary() / segmentedControl(...)" },
  { name: "TextInput / TextArea / Search", cat: "input", role: "INPUT", zh: "单行/密码/多行输入、实时校验 FormField、带清空按钮的 SearchInput 与剪贴板支持。", en: "Single-line, password, multi-line TextArea, validated FormField, and SearchInput.", dsl: "formField(..., textInput(name)) / searchInput(...)" },
  { name: "NumberInput & OtpInput", cat: "input", role: "INPUT", zh: "步进数值微调框（上下限约束）与 4–8 位独立格子验证码输入框。", en: "Bounded numeric stepper and multi-cell 4–8 digit verification code input.", dsl: "numberInput(qty, 0, 99, 1) / otpInput(code, 6)" },
  { name: "Checkbox / Switch / Radio / Select", cat: "input", role: "CHOICE", zh: "矢量勾选复选框、胶囊拨动开关、泛型单选组与浮层下拉选择器 Select。", en: "Vector Checkbox, pill Switch, generic RadioGroup, and overlay-rendered Select combobox.", dsl: "toggleSwitch(sw, ...) / select(backend, opts)" },
  { name: "Slider & RangeSlider", cat: "input", role: "SLIDER", zh: "单点滑块与双拇指区间范围滑块，支持鼠标拖拽与键盘步进。", en: "Single-thumb Slider and dual-thumb RangeSlider with pointer drag and arrow keys.", dsl: "slider(v, 0, 100, 1) / rangeSlider(lo, hi, 0, 100)" },
  { name: "Rating / ColorPicker / DatePicker", cat: "input", role: "PICKER", zh: "5 星矢量评分、实时调色盘拾色器与完整月历网格 DatePicker。", en: "Vector star Rating, swatch ColorPicker, and interactive monthly calendar DatePicker.", dsl: "rating(r, 5) / colorPicker(c) / datePicker(d)" },
  { name: "SplitPane & Accordion", cat: "layout", role: "LAYOUT", zh: "可实时拖拽调整比例的 SplitPane 分割面板与可折叠展开的 Accordion 手风琴。", en: "Draggable SplitPane divider and collapsible Accordion disclosure panels.", dsl: "splitPane(left, right, 0.42f) / accordion(...)" },
  { name: "FlexBox / Card / ScrollView", cat: "layout", role: "LAYOUT", zh: "Row/Column/Stack/Box 弹性容器、Elevated Card、裁剪滚动视图与 Dynamic 响应式节点。", en: "Row/Column/Stack/Box Flexbox, elevated Card, clipped ScrollView, and reactive Dynamic.", dsl: "card().gap(14) / scrollView(content)" },
  { name: "Avatar / Badge / Tag / Chip", cat: "layout", role: "DISPLAY", zh: "在线状态指示头像、5 语义色 Badge、可关闭 Tag、筛选 Chip 与 Kbd 快捷键帽。", en: "Presence Avatar, 5-tone Badge, closable Tag, filter Chip, and tactile Kbd keycaps.", dsl: "avatar(\"CM\").status(ONLINE) / chip(\"GPU\", sig)" },
  { name: "Icon / CodeBlock / Skeleton / StatCard", cat: "layout", role: "DISPLAY", zh: "22 种纯矢量内置图标、带语言标签的代码块、骨架屏、空状态与 KPI 指标卡片。", en: "22 built-in vector Icons, styled CodeBlock, Skeleton shimmer, EmptyState, and StatCard.", dsl: "icon(Icon.Kind.STAR, 18) / statCard(...)" },
  { name: "Sortable Data Table", cat: "data", role: "TABLE", zh: "支持点击列头升降序排序、行选中高亮与列权重配比的原生数据表格。", en: "Native data table with clickable ascending/descending column sorting and row selection.", dsl: "table(columns, rows, selectedIdx)" },
  { name: "TreeView & Virtual ListView", cat: "data", role: "DATA", zh: "可展开折叠的层级文件树 TreeView 与 O(可见行) 200+ 项虚拟化列表 ListView。", en: "Expandable hierarchical TreeView and O(visible) virtualized ListView.", dsl: "treeView(roots, sel) / listView(items, sel, ...)" },
  { name: "BarChart / Sparkline / Timeline", cat: "data", role: "CHART", zh: "GPU 矢量柱状图、迷你折线趋势图 Sparkline 与垂直事件时间轴 Timeline。", en: "GPU vector BarChart, compact Sparkline trendline, and semantic vertical Timeline.", dsl: "barChart(data) / sparkline(pts) / timeline(items)" },
  { name: "Sidebar / Tabs / Breadcrumb", cat: "nav", role: "NAV", zh: "分组左侧导航栏 Sidebar（带计数角标）、分段 Tabs、面包屑、Pagination 分页与 Stepper 步骤条。", en: "Grouped left Sidebar with badges, segmented Tabs, Breadcrumb, Pagination, and Stepper.", dsl: "sidebar(page, groups, 232) / stepper(steps, idx)" },
  { name: "Dialog / Drawer / CommandPalette", cat: "nav", role: "OVERLAY", zh: "焦点锁定模态弹窗 Dialog、右侧滑出抽屉 Drawer 与 Ctrl+K 实时搜索命令面板。", en: "Focus-trapped modal Dialog, right slide-over Drawer, and Ctrl+K searchable CommandPalette.", dsl: "dialog(...) / drawer(...) / commandPalette(...)" },
  { name: "Alert / Toast / Popover / Progress", cat: "nav", role: "FEEDBACK", zh: "4 语义色 Alert、堆叠通知 ToastHost、浮层 Popover/Tooltip/DropdownMenu、环形进度与 Spinner。", en: "4-tone Alert, stackable ToastHost, Popover/Tooltip/DropdownMenu, CircularProgress, and Spinner.", dsl: "toastHost.push(...) / circularProgress(...)" }
];

const CMP_ROWS = {
  zh: [
    ["图形与文本管线", "<strong>Direct3D 11 + Direct2D + DirectWrite</strong><br /><span class=\"sub\">内置纯 Java CPU 光栅化降级</span>", "Chromium / 系统 WebView DOM", "Java2D / Prism 传统渲染管线"],
    ["系统原生调用", "<strong>Java 25 FFM（零 JNI / 零 C 代码）</strong>", "C++ Addons + JSON IPC", "重度平台 JNI 动态库"],
    ["自定义窗口顶栏", "<strong>原生支持（DWM 圆角 + 拖拽 + 8向缩放）</strong>", "Frameless BrowserWindow", "需手动 Hack 原生装饰"],
    ["静置资源占用", "<strong>静置 0 帧（阻塞 GetMessageW）</strong>", "多进程常驻高内存占用", "常驻渲染与事件线程"],
    ["免窗口自动化测试", "<strong>内置 Headless + 无障碍树断言</strong>", "依赖重型浏览器测试驱动", "依赖真实屏幕与 Robot"]
  ],
  en: [
    ["Graphics & Text", "<strong>Direct3D 11 + Direct2D + DirectWrite</strong><br /><span class=\"sub\">Built-in pure-Java CPU rasterizer fallback</span>", "Chromium / System WebView DOM", "Legacy Java2D / Prism pipeline"],
    ["Native OS Calls", "<strong>Java 25 FFM (Zero JNI / Zero C glue)</strong>", "C++ Addons + JSON IPC", "Heavy platform JNI shared libraries"],
    ["Custom TitleBar", "<strong>First-class (DWM corners + drag + resize)</strong>", "Frameless BrowserWindow", "Manual native window hacks"],
    ["Idle Footprint", "<strong>Idle: 0 Frames (blocks on GetMessageW)</strong>", "Multi-process browser memory", "Resident render/event threads"],
    ["Automated UI Tests", "<strong>Built-in Headless + A11y tree assertions</strong>", "Heavy browser automation drivers", "Screen-dependent AWT Robot"]
  ]
};

// State
let activeArchKey = "ui";
let currentSnippet = "titlebar";
let currentCompFilter = "all";
let simFrames = 1;
let simClicks = 0;

// DOM refs
const langToggleBtn = document.getElementById("lang-toggle");
const archNodes = document.querySelectorAll("[data-arch]");
const archModule = document.getElementById("arch-module");
const archTitle = document.getElementById("arch-title");
const archDesc = document.getElementById("arch-desc");
const archFiles = document.getElementById("arch-files");
const codeTabs = document.querySelectorAll(".code-tab");
const codeDisplay = document.getElementById("code-display");
const copyCodeBtn = document.getElementById("copy-code-btn");
const simFramesEl = document.getElementById("sim-frames");
const simNameEl = document.getElementById("sim-name");
const simGreetingEl = document.getElementById("sim-greeting");
const simClicksEl = document.getElementById("sim-clicks");
const simSliderEl = document.getElementById("sim-slider");
const simPctEl = document.getElementById("sim-pct");
const simFillEl = document.getElementById("sim-progress-fill");
const compGrid = document.getElementById("comp-grid");
const filterPills = document.querySelectorAll(".filter-pill[data-filter]");
const shotPills = document.querySelectorAll("[data-shot]");
const showcaseImg = document.getElementById("showcase-img");
const cmpTbody = document.getElementById("cmp-tbody");

function applyLanguage(lang) {
  currentLang = lang;
  const dict = I18N[lang];
  document.documentElement.lang = lang === "zh" ? "zh-CN" : "en";
  document.title = lang === "zh"
    ? "MyJava — 纯 Java 25 原生 GPU 桌面端开发框架"
    : "MyJava — Pure Java 25 GPU-Native Desktop UI Framework";
  langToggleBtn.textContent = lang === "zh" ? "EN" : "中文";

  document.querySelectorAll("[data-i18n]").forEach(el => {
    const key = el.dataset.i18n;
    if (dict[key] !== undefined) el.textContent = dict[key];
  });
  document.querySelectorAll("[data-i18n-html]").forEach(el => {
    const key = el.dataset.i18nHtml;
    if (dict[key] !== undefined) el.innerHTML = dict[key];
  });

  renderArch(activeArchKey);
  renderComponents(currentCompFilter);
  renderComparison();
  updateSimLabels();
}

function renderArch(key) {
  activeArchKey = key;
  const data = ARCH_DATA[key] || ARCH_DATA.ui;
  const loc = data[currentLang];
  archNodes.forEach(n => n.classList.toggle("active", n.dataset.arch === key));
  archModule.textContent = data.module;
  archTitle.textContent = loc.title;
  archDesc.textContent = loc.desc;
  archFiles.innerHTML = data.files.map(f => `<li>${f}</li>`).join("");
}

function renderCode(key) {
  currentSnippet = key;
  codeTabs.forEach(t => t.classList.toggle("active", t.dataset.code === key));
  codeDisplay.textContent = CODE_SNIPPETS[key];
}

function renderComponents(filter) {
  currentCompFilter = filter;
  const list = filter === "all" ? COMPONENTS : COMPONENTS.filter(c => c.cat === filter);
  compGrid.innerHTML = list.map(c => `
    <article class="comp-card">
      <div class="comp-top">
        <span class="comp-name">${c.name}</span>
        <span class="comp-role">${c.role}</span>
      </div>
      <p class="comp-desc">${c[currentLang]}</p>
      <code class="comp-dsl">${c.dsl}</code>
    </article>
  `).join("");
}

function renderComparison() {
  cmpTbody.innerHTML = CMP_ROWS[currentLang].map(row => `
    <tr>
      <td>${row[0]}</td>
      <td class="col-hl">${row[1]}</td>
      <td>${row[2]}</td>
      <td>${row[3]}</td>
    </tr>
  `).join("");
}

function updateSimLabels() {
  const name = simNameEl.value.trim() || (currentLang === "zh" ? "开发者" : "Developer");
  simGreetingEl.textContent = currentLang === "zh" ? `欢迎回来，${name}` : `Welcome back, ${name}`;
  simFramesEl.textContent = currentLang === "zh" ? `渲染帧: ${simFrames}` : `Frames: ${simFrames}`;
  simClicksEl.textContent = currentLang === "zh" ? `点击: ${simClicks}` : `Clicks: ${simClicks}`;
}

function bumpFrame() {
  simFrames += 1;
  updateSimLabels();
}

function copyText(text, btn) {
  navigator.clipboard?.writeText(text).catch(() => {});
  btn.textContent = I18N[currentLang]["common.copied"];
  setTimeout(() => { btn.textContent = I18N[currentLang]["common.copy"]; }, 1400);
}

// Event bindings
langToggleBtn.addEventListener("click", () => {
  const next = currentLang === "zh" ? "en" : "zh";
  if (simNameEl.value === "陈明" && next === "en") simNameEl.value = "Alex Chen";
  else if (simNameEl.value === "Alex Chen" && next === "zh") simNameEl.value = "陈明";
  applyLanguage(next);
});

archNodes.forEach(node => node.addEventListener("click", () => renderArch(node.dataset.arch)));
codeTabs.forEach(t => t.addEventListener("click", () => renderCode(t.dataset.code)));
copyCodeBtn.addEventListener("click", () => copyText(CODE_SNIPPETS[currentSnippet], copyCodeBtn));
document.querySelectorAll("[data-copy]").forEach(btn => {
  btn.addEventListener("click", () => copyText(btn.dataset.copy, btn));
});

simNameEl.addEventListener("input", bumpFrame);
document.getElementById("sim-inc").addEventListener("click", () => { simClicks += 1; bumpFrame(); });
document.getElementById("sim-reset").addEventListener("click", () => {
  if (simClicks !== 0) { simClicks = 0; bumpFrame(); }
});
simSliderEl.addEventListener("input", () => {
  const v = simSliderEl.value;
  simPctEl.textContent = `${v}%`;
  simFillEl.style.width = `${v}%`;
  bumpFrame();
});

filterPills.forEach(p => {
  p.addEventListener("click", () => {
    filterPills.forEach(x => x.classList.remove("active"));
    p.classList.add("active");
    renderComponents(p.dataset.filter);
  });
});

shotPills.forEach(p => {
  p.addEventListener("click", () => {
    shotPills.forEach(x => x.classList.remove("active"));
    p.classList.add("active");
    if (showcaseImg) showcaseImg.src = p.dataset.shot;
  });
});

// Initialize
renderCode("titlebar");
applyLanguage("zh");
