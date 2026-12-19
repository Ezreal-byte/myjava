const ARCH_DATA = {
  ui: {
    module: "myjava-ui",
    title: "纯 Java 声明式 UI、Flexbox 布局与 22+ 原生组件",
    desc: "通过静态 DSL（import static io.myjava.ui.Ui.*）直接用 Java 声明整棵界面树，包含自定义顶部操作栏 TitleBar、矢量 BrandLogo、Signal/Computed 响应式状态、Flexbox 布局引擎、深浅 Theme、Focus 焦点环与 Keymap 快捷键。",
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
    title: "免窗口 Headless JUnit 5 测试驱动",
    desc: "无需打开系统窗口即可在 CI 运行端到端 UI 测试：按无障碍角色或 testId 查询组件、模拟点击/输入/快捷键/窗口最大化、断言 Idle: 0 frames，并支持导出 CPU 像素快照。",
    files: [
      "io.myjava.test.UiTestHarness",
      "UiComponentsHeadlessTest.java",
      "ShowcaseAppTest.java (TitleBar + E2E)"
    ]
  },
  gfx: {
    module: "myjava-gfx",
    title: "图形内核：Canvas、保留场景图、脏区追踪与 Idle 零帧",
    desc: "使用 sealed interface DrawOp 将组件录制为不可变 DisplayList 缓存在 SceneNode 中。FrameScheduler 严格确保无状态变更、无动画时完全零重绘（Idle: zero frames）。",
    files: [
      "io.myjava.gfx.canvas.Canvas / DisplayList",
      "io.myjava.gfx.scene.Scene / SceneNode / DamageTracker",
      "io.myjava.gfx.scene.FrameScheduler",
      "io.myjava.gfx.text.TextShaper / ShapedText"
    ]
  },
  window: {
    module: "myjava-platform (Win32 FFM + DWM)",
    title: "自定义无边框原生窗口与零 JNI 事件循环",
    desc: "基于 JDK 25 FFM 直接调用 Win32 与 dwmapi：WM_NCCALCSIZE 移除默认系统白条、WM_NCHITTEST 保留四边自由缩放、DWM 保留 Windows 11 原生圆角与阴影、HTCAPTION 支持原生拖曳与贴靠分屏，空闲时阻塞 GetMessageW 达 0% CPU。",
    files: [
      "io.myjava.platform.win32.Win32Native",
      "io.myjava.platform.win32.Win32Window",
      "io.myjava.platform.win32.Win32PlatformBackend"
    ]
  },
  headless: {
    module: "myjava-platform (Headless)",
    title: "无头平台后端（零窗口 CI 运行）",
    desc: "通过 HeadlessWindow 与内置 CPU 光栅化器同步驱动完整布局、渲染、窗口状态与无障碍树更新，毫秒级执行自动化回归测试。",
    files: [
      "io.myjava.platform.headless.HeadlessPlatformBackend",
      "io.myjava.platform.headless.HeadlessWindow"
    ]
  },
  cpu: {
    module: "myjava-gfx (CPU) + myjava-platform (GDI)",
    title: "内置纯 Java SDF CPU 软件光栅化器（No-GPU 降级）",
    desc: "无 GPU 环境或指定 -Dmyjava.backend=cpu 时自动切换：纯 Java 渲染抗锯齿 SDF 圆角矩形、渐变、软阴影、裁剪栈与位图文字，通过 Win32 StretchDIBits 直接呈现。",
    files: [
      "io.myjava.gfx.cpu.CpuRasterizer / CpuCanvas",
      "io.myjava.gfx.cpu.PixelBuffer / BitmapFont",
      "io.myjava.platform.win32.GdiCpuSurface"
    ]
  },
  a11y: {
    module: "myjava-a11y + Win32UiaBridge",
    title: "跨平台无障碍树与增量 Diff 引擎",
    desc: "每帧自动同步不可变 A11yTree 并计算 A11yTreeDiff，Windows 端通过 FFM COM upcallStub 响应 WM_GETOBJECT 暴露 IRawElementProviderSimple。",
    files: [
      "io.myjava.a11y.A11yTree / A11yNode / A11yTreeDiff",
      "io.myjava.a11y.A11yBridge (SPI)",
      "io.myjava.platform.win32.Win32UiaBridge"
    ]
  },
  windows: {
    module: "myjava-platform (Windows 11 GPU)",
    title: "Windows Direct3D 11 + Direct2D 1.1 + DirectWrite",
    desc: "纯 Java FFM 创建硬件 ID3D11Device 与 DXGI FLIP_DISCARD 交换链，绑定 ID2D1DeviceContext 硬件加速绘制矢量与圆角，并用 DirectWrite 提供 ClearType 中文排版与精准光标命中测试。",
    files: [
      "io.myjava.platform.win32.ComSupport",
      "io.myjava.platform.win32.D3D11GpuSurface",
      "io.myjava.platform.win32.D2DCanvas",
      "io.myjava.platform.win32.DirectWriteTextShaper"
    ]
  },
  macos: {
    module: "myjava-platform (macOS SPI)",
    title: "macOS 原生后端 SPI 扩展接口",
    desc: "已通过 PlatformBackend / PlatformRegistry 预留清晰边界，可直接通过 JDK 25 FFM 接入 Objective-C Runtime（Cocoa）、Metal 管线、CoreText 与 NSAccessibility。",
    files: [
      "io.myjava.platform.PlatformBackend (SPI)",
      "io.myjava.platform.macos.MacOsPlatformBackend"
    ]
  },
  linux: {
    module: "myjava-platform (Linux SPI)",
    title: "Linux 原生后端 SPI 扩展接口",
    desc: "已通过 PlatformBackend / PlatformRegistry 预留清晰边界，可直接通过 JDK 25 FFM 接入 XCB/Wayland、Vulkan、Pango/Cairo 与 AT-SPI。",
    files: [
      "io.myjava.platform.PlatformBackend (SPI)",
      "io.myjava.platform.linux.LinuxPlatformBackend"
    ]
  }
};

const CODE_SNIPPETS = {
  titlebar: `MyJavaApp.create("MyJava Studio", 1180, 780)
    .customTitleBar(true) // 原生 DWM 圆角 + 拖拽 + 四边缩放
    .theme(() -> darkMode.get() ? Theme.dark() : Theme.light())
    .root(host -> column().widthFill().heightFill().children(
        titleBar(
            row().gap(10).align(CENTER).children(
                brandLogo(30),
                text("MyJava Studio").semibold()
            ),
            tabs(activeTab, List.of("Components", "Layout", "Inspector")),
            row().gap(8).children(
                badge("GPU · D3D11").success(),
                toggleSwitch(darkMode, "Dark")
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

        MyJavaApp.create("Hello MyJava", 640, 420)
            .root(column().padding(28).gap(16).children(
                text(() -> "Count: " + count.get()).title(),
                row().gap(10).children(
                    button("Increment").primary()
                        .onClick(() -> count.update(v -> v + 1)),
                    button("Reset").ghost()
                        .onClick(() -> count.set(0))
                )
            ))
            .run();
    }
}`,
  form: `var name = Signal.of("Alex Chen");
var token = Signal.of("mj_live_9f4e2a8c");
var progress = Signal.of(68f);

card().gap(14).children(
    text("Profile Configuration").heading(),
    textInput(name).placeholder("Your display name"),
    textInput(token).password(true),
    slider(progress, 0f, 100f, 1f),
    progressBar(() -> progress.get() / 100f)
);`,
  test: `@Test
void showcaseObeysIdleZeroFramesAndCustomChrome() {
    try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
        test.assertTextPresent("Welcome back, Alex Chen");
        test.assertIdleZeroFrames(); // 静置 0 新增渲染帧

        test.findByTestId("btn-primary").click();
        test.assertTextPresent("Clicks: 1");

        test.findByTestId("win-maximize").click();
        assertTrue(test.window().isMaximized());
    }
}`
};

const COMPONENTS = [
  { name: "TitleBar", cat: "chrome", role: "GROUP", desc: "自定义无边框顶部操作栏：支持拖拽移动、双击最大化、左中右插槽及最小化/最大化/关闭按钮。", dsl: "titleBar(left, center, right)" },
  { name: "BrandLogo", cat: "chrome", role: "GROUP", desc: "纯矢量 Canvas 渲染的 MyJava Prism-M 专属品牌 Logo，GPU/CPU 双后端清晰锐利。", dsl: "brandLogo(30)" },
  { name: "Box / FlexBox", cat: "layout", role: "GROUP", desc: "支持背景色、渐变、边框、圆角、软阴影与裁剪的通用 Flexbox 容器。", dsl: "box().padding(16).radius(12)" },
  { name: "Row & Column", cat: "layout", role: "GROUP", desc: "水平 / 垂直主轴弹性容器，支持 gap、flexGrow、justify 与 align。", dsl: "row().gap(12).align(CENTER)" },
  { name: "Stack", cat: "layout", role: "GROUP", desc: "Z 轴层叠布局容器，用于承载模态弹窗、浮层与角标。", dsl: "stack().children(shell, modal)" },
  { name: "Card", cat: "layout", role: "GROUP", desc: "自带表面色、1px 细边框与柔和阴影的现代 elevated 卡片。", dsl: "card().gap(14).children(...)" },
  { name: "ScrollView", cat: "layout", role: "SCROLL_AREA", desc: "支持鼠标滚轮与滚动条拖拽的视口裁剪滚动容器。", dsl: "scrollView(content)" },
  { name: "Spacer & Divider", cat: "layout", role: "SEPARATOR", desc: "弹性占位器与水平/垂直 1px 清晰分割线。", dsl: "spacer() / divider()" },
  { name: "Dynamic", cat: "layout", role: "GROUP", desc: "响应式结构切换容器，按 key Signal 精确重建子视图。", dsl: "dynamic(tab::get, idx -> ...)" },
  { name: "Text", cat: "display", role: "TEXT", desc: "支持静态或响应式文本、DirectWrite ClearType 排版、多级字号与等宽字体。", dsl: "text(() -> \"Hi \" + name.get())" },
  { name: "Badge", cat: "display", role: "BADGE", desc: "5 种语义色胶囊状态标签（Neutral/Primary/Success/Warning/Danger）。", dsl: "badge(\"GPU · D3D11\").success()" },
  { name: "ProgressBar", cat: "display", role: "PROGRESS_BAR", desc: "渐变填充圆角进度条，响应式绑定 0.0~1.0 浮点进度。", dsl: "progressBar(() -> val.get())" },
  { name: "Button", cat: "input", role: "BUTTON", desc: "Primary/Secondary/Ghost/Danger 四种样式，支持 Hover/Active/Disabled 与键盘触发。", dsl: "button(\"Save\").primary().onClick(...)" },
  { name: "TextInput", cat: "input", role: "TEXT_INPUT", desc: "单行输入框：光标命中测试、选区、Ctrl+A/C/V/X 剪贴板、密码掩码与 IME 锚点。", dsl: "textInput(sig).placeholder(...)" },
  { name: "TextArea", cat: "input", role: "TEXT_AREA", desc: "多行自动换行文本编辑器，支持 Enter 换行与鼠标点击定位光标。", dsl: "textArea(notes).height(104)" },
  { name: "Checkbox", cat: "input", role: "CHECKBOX", desc: "矢量勾选复选框，支持点击与 Space/Enter 键盘切换。", dsl: "checkbox(flag, \"Enable GPU\")" },
  { name: "Switch", cat: "input", role: "SWITCH", desc: "现代胶囊拨动开关，内置柔和滑块阴影与键盘焦点环。", dsl: "toggleSwitch(dark, \"Dark\")" },
  { name: "RadioGroup", cat: "input", role: "RADIO_GROUP", desc: "水平或垂直单选组，类型安全绑定任意泛型 Signal<T>。", dsl: "radioGroup(tier, opts, true)" },
  { name: "Slider", cat: "input", role: "SLIDER", desc: "支持鼠标点击拖拽与方向键步进微调的交互滑块。", dsl: "slider(vol, 0, 100, 1)" },
  { name: "Select", cat: "nav", role: "COMBO_BOX", desc: "基于 Overlay 弹层的下拉选择器，永不被父卡片裁剪。", dsl: "select(backend, options)" },
  { name: "Tabs", cat: "nav", role: "TAB_LIST", desc: "分段胶囊标签栏，带选中浮起卡片效果与 Tab 键盘焦点。", dsl: "tabs(activeTab, labels)" },
  { name: "ListView & Dialog", cat: "nav", role: "LIST / DIALOG", desc: "O(visible) 视口虚拟化列表 + 焦点锁定模态对话框（Escape/遮罩关闭）。", dsl: "listView(...) / dialog(...)" }
];

// Architecture Inspector
const archNodes = document.querySelectorAll("[data-arch]");
const archModule = document.getElementById("arch-module");
const archTitle = document.getElementById("arch-title");
const archDesc = document.getElementById("arch-desc");
const archFiles = document.getElementById("arch-files");

function renderArch(key) {
  const data = ARCH_DATA[key] || ARCH_DATA.ui;
  archNodes.forEach(n => n.classList.toggle("active", n.dataset.arch === key));
  archModule.textContent = data.module;
  archTitle.textContent = data.title;
  archDesc.textContent = data.desc;
  archFiles.innerHTML = data.files.map(f => `<li>${f}</li>`).join("");
}
archNodes.forEach(node => node.addEventListener("click", () => renderArch(node.dataset.arch)));
renderArch("ui");

// Code Tabs
const codeTabs = document.querySelectorAll(".code-tab");
const codeDisplay = document.getElementById("code-display");
const copyCodeBtn = document.getElementById("copy-code-btn");
let currentSnippet = "titlebar";

function renderCode(key) {
  currentSnippet = key;
  codeTabs.forEach(t => t.classList.toggle("active", t.dataset.code === key));
  codeDisplay.textContent = CODE_SNIPPETS[key];
}
codeTabs.forEach(t => t.addEventListener("click", () => renderCode(t.dataset.code)));
renderCode("titlebar");

copyCodeBtn.addEventListener("click", () => copyText(CODE_SNIPPETS[currentSnippet], copyCodeBtn));
document.querySelectorAll("[data-copy]").forEach(btn => {
  btn.addEventListener("click", () => copyText(btn.dataset.copy, btn));
});

function copyText(text, btn) {
  navigator.clipboard?.writeText(text).catch(() => {});
  const old = btn.textContent;
  btn.textContent = "已复制 ✓";
  setTimeout(() => { btn.textContent = old; }, 1400);
}

// Idle: 0 Frames Simulator
let simFrames = 1;
let simClicks = 0;
const simFramesEl = document.getElementById("sim-frames");
const simNameEl = document.getElementById("sim-name");
const simGreetingEl = document.getElementById("sim-greeting");
const simClicksEl = document.getElementById("sim-clicks");
const simSliderEl = document.getElementById("sim-slider");
const simPctEl = document.getElementById("sim-pct");
const simFillEl = document.getElementById("sim-progress-fill");

function bumpFrame() {
  simFrames += 1;
  simFramesEl.textContent = `Frames: ${simFrames}`;
}
simNameEl.addEventListener("input", () => {
  simGreetingEl.textContent = `Welcome back, ${simNameEl.value.trim() || "Developer"}`;
  bumpFrame();
});
document.getElementById("sim-inc").addEventListener("click", () => {
  simClicks += 1;
  simClicksEl.textContent = `Clicks: ${simClicks}`;
  bumpFrame();
});
document.getElementById("sim-reset").addEventListener("click", () => {
  if (simClicks !== 0) {
    simClicks = 0;
    simClicksEl.textContent = "Clicks: 0";
    bumpFrame();
  }
});
simSliderEl.addEventListener("input", () => {
  const v = simSliderEl.value;
  simPctEl.textContent = `${v}%`;
  simFillEl.style.width = `${v}%`;
  bumpFrame();
});

// Components Gallery
const compGrid = document.getElementById("comp-grid");
const filterPills = document.querySelectorAll(".filter-pill");

function renderComponents(filter) {
  const list = filter === "all" ? COMPONENTS : COMPONENTS.filter(c => c.cat === filter);
  compGrid.innerHTML = list.map(c => `
    <article class="comp-card">
      <div class="comp-top">
        <span class="comp-name">${c.name}</span>
        <span class="comp-role">${c.role}</span>
      </div>
      <p class="comp-desc">${c.desc}</p>
      <code class="comp-dsl">${c.dsl}</code>
    </article>
  `).join("");
}
filterPills.forEach(p => {
  p.addEventListener("click", () => {
    filterPills.forEach(x => x.classList.remove("active"));
    p.classList.add("active");
    renderComponents(p.dataset.filter);
  });
});
renderComponents("all");
