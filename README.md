<p align="center">
  <img src="docs/logo.svg" alt="MyJava Logo" width="88" height="88" />
</p>

<h1 align="center">MyJava</h1>

<p align="center">
  <strong>纯 Java 25 原生 GPU 桌面端开发框架 — 零 JNI、无 WebView、静置零帧渲染。</strong>
</p>

<p align="center">
  <code>纯 Java 优先</code> · <code>原生 GPU 渲染</code> · <code>无 WebView</code> · <code>零 JNI</code> · <code>静置零帧</code> · <code>0 外部运行时依赖</code>
</p>

<p align="center">
  <strong>简体中文</strong> | <a href="README_EN.md">English</a> ·
  <a href="https://ezreal-byte.github.io/myjava/"><strong>🌐 官方网站</strong></a> ·
  <a href="#快速开始"><strong>🚀 快速开始</strong></a> ·
  <a href="#分层架构"><strong>📐 架构设计</strong></a>
</p>

---

**MyJava** 是一个基于 **Java 25 LTS** 正式版 **Foreign Function & Memory (FFM) API (`java.lang.foreign`)** 构建的独立原生桌面端开发框架。

MyJava 统一接管原生窗口管理（含自定义无边框顶部操作栏）、输入事件、DirectWrite 文本排版与输入法锚点、焦点导航、全局快捷键、Flexbox 布局、22+ 原生自绘组件、保留场景图 GPU/CPU 渲染、跨平台无障碍树以及免窗口自动化测试——让业务应用专注领域逻辑本身。

<p align="center">
  <img src="docs/demo-gpu.png" alt="MyJava Studio — Windows 11 Direct3D 11 + Direct2D + DirectWrite 中文实机截图" width="920" />
</p>

---

## 核心特性

- **纯 Java 声明式 UI，零样板文件**：使用纯 Java 25 流畅 DSL 与细粒度响应式状态（`Signal<T>` / `Computed<T>`）声明整个界面树、主题令牌、焦点规则与快捷键。无需 XML、FXML、CSS 解析器或 JavaScript 桥接。
- **基于 JDK 25 FFM 直调系统原生 API（零 JNI）**：直接调用 `user32`、`gdi32`、`imm32`、`dwmapi`、`d3d11`、`dxgi`、`d2d1`、`dwrite`、`uiautomationcore`，**零 C/C++ 胶水代码**，核心运行时 **0 第三方 JAR 依赖**。
- **原生 GPU 管线 + 内置纯 Java CPU 光栅化降级**：Windows 11 默认运行在硬件 **Direct3D 11 + DXGI Flip-Model 交换链 + Direct2D 1.1 + DirectWrite** 管线上；无 GPU 环境或指定 `-Dmyjava.backend=cpu` 时自动切换至内置纯 Java SDF 软件光栅化器。
- **静置零帧（Idle: zero frames）**：保留场景图 `SceneNode` 缓存不可变 `DisplayList` 并通过 `DamageTracker` 追踪最小脏区；无状态变更、无活跃动画时，Win32 事件循环阻塞在 `GetMessageW`，静置 CPU 占用趋近 **0%**、渲染帧数为 **0**。
- **开箱即用的自定义无边框顶部操作栏**：通过 `.customTitleBar(true)` + `titleBar(left, center, right)` 替换系统默认标题栏，同时完整保留 Windows 11 DWM 原生圆角阴影、Aero Snap 拖拽（`HTCAPTION`）、双击最大化与 8 向边缘缩放（`WM_NCHITTEST`）。
- **无障碍优先 & 免窗口 Headless 测试**：每帧生成不可变 `A11yTree` 与增量 `A11yTreeDiff` 并桥接至 Windows UI Automation（`WM_GETOBJECT`）；`myjava-test` 支持在 CI 中**不打开任何系统窗口**直接运行端到端 JUnit 5 UI 测试。

---

## 分层架构

```text
你的应用层                               MYJAVA FRAMEWORK (纯 Java 25)                      操作系统原生 API
──────────                               ─────────────────────────────                      ────────────────
┌─────────────────────────┐              ┌─────────────────────────────────────────┐        ┌─────────────────────────────────┐
│ Java 桌面应用           │              │ myjava-gfx                              │        │ Windows（FFM 已完整实现）       │
│ ui · 22+ 原生组件       │   纯 Java    │ Canvas · 保留场景图 · 文本排版          │ 直调系统│ Win32 · Direct3D 11 · Direct2D  │
│ 主题 · 焦点 · 快捷键    │  声明式 UI   │ Idle: zero frames（静置零帧）         │ 原生API │ DirectWrite · DWM · UIA         │
│ 自定义 TitleBar · Logo  │ ───────────▶ ├──────────────┬───────────┬──────────────┤ ◀────▶ ├─────────────────────────────────┤
├─────────────────────────┤              │ 原生窗口     │ 无头后端  │ CPU 光栅化   │        │ macOS（SPI 预留）               │
│ mvn test (JUnit 5)      │              ├──────────────┴───────────┴──────────────┤        │ Cocoa · Metal · CoreText        │
│ 无需打开系统窗口        │              │ myjava-a11y（跨平台无障碍树）           │        ├─────────────────────────────────┤
└─────────────────────────┘              │ UI Automation · NSA11y SPI · AT-SPI SPI │        │ Linux（SPI 预留）               │
                                         └─────────────────────────────────────────┘        │ XCB · Vulkan · Pango / Cairo    │
                                                                                            ├─────────────────────────────────┤
                                                                                            │ 无 GPU 降级（已实现）           │
                                                                                            │ 内置纯 Java CPU 光栅化器        │
                                                                                            └─────────────────────────────────┘
```

### 职责边界

| 层级 | 核心职责 |
| :--- | :--- |
| **MyJava 框架层** | 原生窗口生命周期、自定义无边框标题栏、Per-Monitor V2 HiDPI 缩放、键鼠/IME 输入、焦点环、全局快捷键、Flexbox 布局、保留场景图、GPU/CPU 渲染、无障碍树与免窗口测试驱动 |
| **业务应用层** | 响应式 `Signal` 状态、领域模型、网络/本地存储与声明式界面组合 |

---

## 快速开始

**前置要求**：**JDK 25 LTS** + **Maven 3.6+**（无需安装任何 C/C++ 原生编译工具链）。

### 1. 运行全模块自动化测试（免窗口 + Windows FFM 实机冒烟）

```powershell
mvn clean test
```

### 2. 启动中英双语 Showcase 演示应用（Direct3D 11 GPU 模式）

```powershell
mvn -pl myjava-demo exec:java
```

> 快捷键：`Ctrl+D` 切换浅色/深色主题，`Ctrl+L` 实时切换中文/English，`Ctrl+1/2/3` 切换标签页。

### 3. 以内置纯 Java CPU 光栅化器启动（无 GPU 降级模式）

```powershell
mvn -pl myjava-demo exec:java -Dmyjava.backend=cpu
```

### 4. 本地预览官方网站（`website/`）

```powershell
jwebserver -p 8080 -d website
```

---

## 最小示例

```java
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import static io.myjava.ui.Ui.*;

public class HelloApp {
    public static void main(String[] args) {
        var count = Signal.of(0);
        var dark = Signal.of(false);

        MyJavaApp.create("你好 MyJava", 760, 480)
                .customTitleBar(true)
                .theme(() -> dark.get() ? Theme.dark() : Theme.light())
                .shortcut("Ctrl+D", "切换深浅主题", () -> dark.update(v -> !v))
                .root(
                        column().widthFill().heightFill().children(
                                titleBar(
                                        row().gap(10).children(brandLogo(28), text("你好 MyJava").semibold()),
                                        null,
                                        toggleSwitch(dark, "深色")
                                ),
                                column().padding(28).gap(16).children(
                                        text(() -> "当前计数：" + count.get()).title(),
                                        row().gap(10).children(
                                                button("增加 +1").primary().onClick(() -> count.update(v -> v + 1)),
                                                button("重置").ghost().onClick(() -> count.set(0))
                                        )
                                )
                        )
                )
                .run();
    }
}
```

### 免窗口自动化测试示例

```java
@Test
void showcaseSupportsBilingualAndZeroIdleFrames() {
    try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
        test.assertTextPresent("欢迎回来，陈明");
        test.assertIdleZeroFrames(); // 静置期间严格保持 0 新增渲染帧

        test.findByTestId("btn-primary").click();
        test.assertTextPresent("点击: 1");

        test.findByTestId("btn-lang").click(); // 一键切换英文界面
        test.assertTextPresent("Welcome back, 陈明");

        test.findByTestId("win-maximize").click();
        assertTrue(test.window().isMaximized());
        test.assertIdleZeroFrames();
    }
}
```

---

## 性能与设计预算

| 设计约束 | 目标 / 当前状态 |
| :--- | :--- |
| **静置渲染帧率** | `0 frames/sec` — 空闲时阻塞于 `GetMessageW`，`0%` 静置 CPU/GPU 占用 |
| **核心运行时依赖** | `0` 个第三方 JAR（纯 JDK 25 标准库；JUnit 5 仅限 `test` 作用域） |
| **原生胶水代码** | `0` 行 C/C++ 或 JNI（纯 `java.lang.foreign` FFM） |
| **高分屏文本与矢量** | Per-Monitor V2 DPI 感知，DirectWrite ClearType + Direct2D 1.1 硬件抗锯齿 |
| **长列表虚拟化** | `ListView` 仅绘制当前视口可见行 `O(visible)` |

---

## 模块结构

| 模块 | 说明 |
| :--- | :--- |
| [`myjava-gfx`](myjava-gfx) | 几何/颜色/渐变/阴影原语、`Canvas`、`DisplayList`、保留 `Scene`/`SceneNode`、`DamageTracker`、`FrameScheduler`、`TextShaper`、内置 SDF `CpuRasterizer` |
| [`myjava-a11y`](myjava-a11y) | 跨平台 `A11yTree`、`A11yNode`、`A11yRole`、`A11yState`、增量 `A11yTreeDiff`、`A11yBridge` SPI |
| [`myjava-platform`](myjava-platform) | `PlatformBackend` SPI、Windows 11 FFM（`Win32`、`DWM`、`Direct3D 11`、`Direct2D 1.1`、`DirectWrite`、`UI Automation`、`GDI CPU`）、`Headless` 后端、macOS/Linux SPI 占位 |
| [`myjava-ui`](myjava-ui) | `Signal`/`Computed`、Flexbox 布局、深浅 `Theme`、`FocusManager`、`Keymap`、`UiHost`、`MyJavaApp`、22+ 原生组件（`TitleBar`、`BrandLogo`、`Button`、`TextInput`、`TextArea`、`Checkbox`、`Switch`、`RadioGroup`、`Slider`、`ProgressBar`、`Select`、`Tabs`、`ScrollView`、`ListView`、`Dialog` 等） |
| [`myjava-test`](myjava-test) | `UiTestHarness` 免窗口 JUnit 5 测试驱动与 PPM 像素快照导出 |
| [`myjava-demo`](myjava-demo) | `MyJava Studio` 中英双语交互式桌面演示应用 |
| [`website`](website) | 纯净白色编辑风格中英双语官方静态网站（已托管至 GitHub Pages） |

---

## 平台支持矩阵

| 平台 | 窗口与顶栏 | GPU 渲染 | 文本排版 | 无障碍接口 | 状态 |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **Windows 10/11 (x64)** | Win32 + DWM 自定义顶栏 | Direct3D 11 + Direct2D 1.1 | DirectWrite (ClearType) | UI Automation (`WM_GETOBJECT`) | **已实现 (FFM)** |
| **No-GPU / Headless** | Win32 GDI / HeadlessWindow | 内置纯 Java SDF CPU 光栅化 | FallbackTextShaper | 内存 `A11yTree` | **已实现** |
| **macOS** | Cocoa (`PlatformBackend` SPI) | Metal | CoreText | NSAccessibility | SPI 预留 |
| **Linux** | XCB / Wayland (`PlatformBackend` SPI) | Vulkan | Pango / Cairo | AT-SPI | SPI 预留 |

---

## 开源协议

Apache-2.0
