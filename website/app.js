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
    "showcase.meta": "Windows 11 实机渲染截图 · 自定义无边框顶部操作栏 · Win32 + Direct3D 11 + Direct2D 1.1 + DirectWrite (125% HiDPI)",
    "showcase.badge": "GPU 实机截图",
    "metric.idle.k": "静置渲染开销",
    "metric.idle.v": "0 帧",
    "metric.idle.s": "阻塞于 Win32 GetMessageW，静置 0% CPU",
    "metric.ffm.k": "原生系统调用",
    "metric.ffm.s": "纯 Java 直调 COM / Win32，零 JNI 胶水",
    "metric.deps.k": "核心运行时依赖",
    "metric.deps.s": "核心 5 模块零第三方运行时依赖",
    "metric.ui.k": "内置组件与窗口栏",
    "metric.ui.v": "22+ 组件",
    "metric.ui.s": "含自定义顶部栏、矢量 Logo 与无障碍树",
    "arch.eyebrow": "分层架构",
    "arch.title": "MyJava 框架架构",
    "arch.desc": "点击下方任意模块查看对应的 Maven 子模块与核心源码类：上层纯 Java 声明式 UI，中层保留场景图与无障碍树，底层零 JNI 直调系统 API。",
    "arch.colApp": "你的应用层",
    "arch.nodeApp": "Java 桌面应用",
    "arch.tagUi": "ui · 22+ 原生组件",
    "arch.tagTheme": "主题 · 焦点 · 快捷键 · 顶栏",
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
    "arch.nodeMac": "macOS（SPI 预留）",
    "arch.nodeLinux": "Linux（SPI 预留）",
    "arch.nodeNoGpu": "无 GPU 降级（已实现）",
    "arch.tagCpu": "内置纯 Java CPU 光栅化器",
    "arch.coreFiles": "核心实现类",
    "tool.ui": "流畅 Java 声明式 DSL",
    "tool.plat": "零 JNI FFM 后端",
    "tool.test": "免窗口 JUnit 5 驱动",
    "tool.pkg": "独立桌面包分发",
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
    "comp.title": "22+ 现代原生自绘组件",
    "comp.desc": "覆盖自定义顶部操作栏、品牌 Logo、完整表单输入、弹性布局、虚拟化列表与焦点锁定弹窗。",
    "comp.f.all": "全部 (22)",
    "comp.f.chrome": "窗口与品牌",
    "comp.f.layout": "布局与容器",
    "comp.f.input": "表单与交互",
    "comp.f.display": "展示与状态",
    "comp.f.nav": "导航与弹层",
    "cmp.eyebrow": "技术定位对比",
    "cmp.title": "纯 Java 桌面框架的现代演进",
    "cmp.desc": "对比 WebView/Electron 封装与传统 Swing/JavaFX，MyJava 追求更薄的系统抽象与更低的静置开销。",
    "cmp.h.dim": "对比维度",
    "qs.eyebrow": "快速上手",
    "qs.title": "三条命令即可运行 MyJava",
    "qs.desc": "仅需 <strong>JDK 25 LTS</strong> 与 <strong>Maven</strong>，无需额外安装 C/C++ 工具链。",
    "qs.s1": "运行全部免窗口测试与 Windows FFM 实机冒烟测试",
    "qs.s2": "启动自定义顶部栏 + Direct3D 11 GPU 中文演示应用",
    "qs.s3": "切换内置纯 Java CPU 光栅化器（无 GPU 降级模式）",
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
    "showcase.meta": "Live Windows 11 Capture · Custom Frameless TitleBar · Win32 + Direct3D 11 + Direct2D 1.1 + DirectWrite (125% HiDPI)",
    "showcase.badge": "Live GPU Capture",
    "metric.idle.k": "Idle Overhead",
    "metric.idle.v": "0 Frames",
    "metric.idle.s": "Blocks inside Win32 GetMessageW (0% idle CPU)",
    "metric.ffm.k": "Native Bridge",
    "metric.ffm.s": "Direct COM / Win32 via FFM, zero JNI",
    "metric.deps.k": "Runtime Deps",
    "metric.deps.s": "Zero third-party JARs across 5 core modules",
    "metric.ui.k": "UI & Window Chrome",
    "metric.ui.v": "22+ Widgets",
    "metric.ui.s": "Custom TitleBar, vector Logo, full A11y tree",
    "arch.eyebrow": "ARCHITECTURE",
    "arch.title": "MyJava Architecture",
    "arch.desc": "Click any block to inspect its Maven module and Java source classes: declarative Java UI on top, retained scene & accessibility in the core, direct zero-JNI OS APIs below.",
    "arch.colApp": "Your Application",
    "arch.nodeApp": "Java app",
    "arch.tagUi": "ui · 22+ components",
    "arch.tagTheme": "Theme · Focus · Keymap · TitleBar",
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
    "arch.nodeMac": "macOS (SPI)",
    "arch.nodeLinux": "Linux (SPI)",
    "arch.nodeNoGpu": "No GPU (Implemented)",
    "arch.tagCpu": "Built-in Java CPU rasterizer",
    "arch.coreFiles": "Core Implementation Classes",
    "tool.ui": "Fluent Java DSL",
    "tool.plat": "Zero-JNI FFM",
    "tool.test": "Headless JUnit 5",
    "tool.pkg": "Standalone bundle",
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
    "comp.title": "22+ Modern Native-Drawn Components",
    "comp.desc": "Includes custom frameless TitleBar, BrandLogo, complete form inputs, Flexbox containers, virtualized ListView, and focus-trapped Dialog.",
    "comp.f.all": "All (22)",
    "comp.f.chrome": "Chrome & Brand",
    "comp.f.layout": "Layout",
    "comp.f.input": "Forms & Inputs",
    "comp.f.display": "Display",
    "comp.f.nav": "Navigation & Overlays",
    "cmp.eyebrow": "COMPARISON",
    "cmp.title": "A Modern Evolution for Java Desktop Apps",
    "cmp.desc": "Compared against WebView/Electron wrappers and legacy Swing/JavaFX, MyJava targets thin direct OS abstractions and zero idle overhead.",
    "cmp.h.dim": "Dimension",
    "qs.eyebrow": "QUICKSTART",
    "qs.title": "Run MyJava in Three Commands",
    "qs.desc": "Requires only <strong>JDK 25 LTS</strong> and <strong>Maven</strong> — zero C/C++ toolchains needed.",
    "qs.s1": "Run all headless UI tests and live Windows FFM smoke tests",
    "qs.s2": "Launch the bilingual Showcase Demo on Direct3D 11 GPU",
    "qs.s3": "Run with the built-in pure-Java CPU rasterizer (No-GPU fallback)",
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
    module: "myjava-platform (macOS SPI)",
    zh: {
      title: "macOS 原生后端 SPI 扩展接口",
      desc: "已通过 PlatformBackend / PlatformRegistry 预留清晰边界，可直接通过 JDK 25 FFM 接入 Objective-C Runtime（Cocoa）、Metal 管线、CoreText 与 NSAccessibility。"
    },
    en: {
      title: "macOS Native Backend SPI Contract",
      desc: "Clean PlatformBackend SPI boundary ready for JDK 25 FFM bindings to Objective-C Runtime (Cocoa), Metal, CoreText, and NSAccessibility."
    },
    files: [
      "io.myjava.platform.PlatformBackend (SPI)",
      "io.myjava.platform.macos.MacOsPlatformBackend"
    ]
  },
  linux: {
    module: "myjava-platform (Linux SPI)",
    zh: {
      title: "Linux 原生后端 SPI 扩展接口",
      desc: "已通过 PlatformBackend / PlatformRegistry 预留清晰边界，可直接通过 JDK 25 FFM 接入 XCB/Wayland、Vulkan、Pango/Cairo 与 AT-SPI。"
    },
    en: {
      title: "Linux Native Backend SPI Contract",
      desc: "Clean PlatformBackend SPI boundary ready for JDK 25 FFM bindings to XCB/Wayland, Vulkan, Pango/Cairo, and AT-SPI."
    },
    files: [
      "io.myjava.platform.PlatformBackend (SPI)",
      "io.myjava.platform.linux.LinuxPlatformBackend"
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
  { name: "TitleBar", cat: "chrome", role: "GROUP", zh: "自定义无边框顶部操作栏：拖拽移动、双击最大化、左中右插槽及最小化/最大化/关闭按钮。", en: "Frameless custom top bar with native drag, double-click maximize, custom slots, and vector window controls.", dsl: "titleBar(left, center, right)" },
  { name: "BrandLogo", cat: "chrome", role: "GROUP", zh: "纯矢量 Canvas 绘制的 MyJava Prism-M 专属品牌 Logo，GPU/CPU 双后端清晰锐利。", en: "Pure-vector Canvas MyJava Prism-M emblem rendered crisply on both GPU and CPU backends.", dsl: "brandLogo(30)" },
  { name: "Box / FlexBox", cat: "layout", role: "GROUP", zh: "支持背景色、渐变、边框、圆角、软阴影与裁剪的通用 Flexbox 容器。", en: "Versatile Flexbox container with fills, gradients, borders, rounded corners, shadows, and clipping.", dsl: "box().padding(16).radius(12)" },
  { name: "Row & Column", cat: "layout", role: "GROUP", zh: "水平 / 垂直主轴弹性容器，支持 gap、flexGrow、justify 与 align。", en: "Horizontal and vertical Flex containers with gap, flexGrow, justify, and align.", dsl: "row().gap(12).align(CENTER)" },
  { name: "Stack", cat: "layout", role: "GROUP", zh: "Z 轴层叠布局容器，用于承载模态弹窗、浮层与角标。", en: "Z-ordered overlay container for modals, popups, and layered compositions.", dsl: "stack().children(shell, modal)" },
  { name: "Card", cat: "layout", role: "GROUP", zh: "自带表面色、1px 细边框与柔和阴影的现代 elevated 卡片。", en: "Elevated surface card with semantic theme background, hairline border, and soft shadow.", dsl: "card().gap(14).children(...)" },
  { name: "ScrollView", cat: "layout", role: "SCROLL_AREA", zh: "支持鼠标滚轮与滚动条拖拽的视口裁剪滚动容器。", en: "Clipped scrollable viewport with smooth mouse wheel and interactive scrollbar thumb.", dsl: "scrollView(content)" },
  { name: "Spacer & Divider", cat: "layout", role: "SEPARATOR", zh: "弹性占位器与水平/垂直 1px 清晰分割线。", en: "Flexible space distribution helper and crisp 1px horizontal/vertical separators.", dsl: "spacer() / divider()" },
  { name: "Dynamic", cat: "layout", role: "GROUP", zh: "响应式结构切换容器，按 key Signal 精确重建子视图（支撑实时语言/页面切换）。", en: "Reactive subtree switcher keyed by a Signal for instant tab or language transitions.", dsl: "dynamic(lang::get, zh -> ...)" },
  { name: "Text", cat: "display", role: "TEXT", zh: "支持静态或响应式文本、DirectWrite ClearType 中英文排版、字号字重与等宽字体。", en: "Static or reactive text with DirectWrite ClearType Latin/CJK shaping, weights, and monospace.", dsl: "text(() -> \"你好 \" + name.get())" },
  { name: "Badge", cat: "display", role: "BADGE", zh: "5 种语义色胶囊状态标签（Neutral/Primary/Success/Warning/Danger）。", en: "Pill status badges with 5 semantic theme variants (Neutral/Primary/Success/Warning/Danger).", dsl: "badge(\"GPU · D3D11\").success()" },
  { name: "ProgressBar", cat: "display", role: "PROGRESS_BAR", zh: "渐变填充圆角进度条，响应式绑定 0.0~1.0 浮点进度。", en: "Gradient rounded progress meter reactively bound to a 0.0–1.0 value supplier.", dsl: "progressBar(() -> val.get())" },
  { name: "Button", cat: "input", role: "BUTTON", zh: "Primary/Secondary/Ghost/Danger 四种样式，支持悬停/按压/禁用态与键盘触发。", en: "Primary, Secondary, Ghost, and Danger buttons with hover/active/disabled states and keyboard trigger.", dsl: "button(\"保存\").primary().onClick(...)" },
  { name: "TextInput", cat: "input", role: "TEXT_INPUT", zh: "单行输入框：光标命中测试、选区、Ctrl+A/C/V/X 剪贴板、密码掩码与输入法锚点。", en: "Single-line input with hit-test caret, selection, clipboard Cut/Copy/Paste, password mask, and IME anchor.", dsl: "textInput(sig).placeholder(...)" },
  { name: "TextArea", cat: "input", role: "TEXT_AREA", zh: "多行自动换行文本编辑器，支持 Enter 换行与鼠标点击定位光标。", en: "Multi-line wrapping text editor with Enter newlines and click-to-place caret.", dsl: "textArea(notes).height(104)" },
  { name: "Checkbox", cat: "input", role: "CHECKBOX", zh: "矢量勾选复选框，支持点击与 Space/Enter 键盘切换。", en: "Vector checkmark checkbox supporting pointer click and Space/Enter keyboard toggle.", dsl: "checkbox(flag, \"启用 GPU\")" },
  { name: "Switch", cat: "input", role: "SWITCH", zh: "现代胶囊拨动开关，内置柔和滑块阴影与键盘焦点环。", en: "Modern pill toggle switch with thumb shadow and focus-visible ring.", dsl: "toggleSwitch(dark, \"深色\")" },
  { name: "RadioGroup", cat: "input", role: "RADIO_GROUP", zh: "水平或垂直单选组，类型安全绑定任意泛型 Signal<T>。", en: "Horizontal or vertical radio group generically bound to Signal<T>.", dsl: "radioGroup(tier, opts, true)" },
  { name: "Slider", cat: "input", role: "SLIDER", zh: "支持鼠标点击拖拽与方向键步进微调的交互滑块。", en: "Continuous or stepped slider with pointer dragging and arrow-key fine control.", dsl: "slider(vol, 0, 100, 1)" },
  { name: "Select", cat: "nav", role: "COMBO_BOX", zh: "基于 Overlay 弹层的下拉选择器，永不被父卡片裁剪。", en: "Overlay-rendered dropdown combobox that never clips inside parent cards.", dsl: "select(backend, options)" },
  { name: "Tabs", cat: "nav", role: "TAB_LIST", zh: "分段胶囊标签栏，带选中浮起卡片效果与 Tab 键盘焦点。", en: "Segmented pill tab bar with elevated active pill and keyboard navigation.", dsl: "tabs(activeTab, labels)" },
  { name: "ListView & Dialog", cat: "nav", role: "LIST / DIALOG", zh: "O(可见行) 视口虚拟化列表 + 焦点锁定模态对话框（Escape/遮罩关闭）。", en: "O(visible) virtualized ListView plus focus-trapped modal Dialog with Escape/backdrop dismiss.", dsl: "listView(...) / dialog(...)" }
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
const filterPills = document.querySelectorAll(".filter-pill");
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

// Initialize
renderCode("titlebar");
applyLanguage("zh");
