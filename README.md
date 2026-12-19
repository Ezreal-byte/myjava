<p align="center">
  <img src="docs/logo.svg" alt="MyJava Logo" width="84" height="84" />
</p>

<h1 align="center">MyJava</h1>

<p align="center">
  <strong>纯 Java 25 原生 GPU 桌面端开发框架</strong><br />
  零 JNI · 无 WebView · 0 核心运行时依赖 · 55+ 原生组件 · 静置零帧 · 86 MB 低内存 · 一键打包 .exe / Setup
</p>

<p align="center">
  <a href="https://ezreal-byte.github.io/myjava/"><strong>官方项目主页 (在线预览)</strong></a> ·
  <a href="README_EN.md"><strong>English README</strong></a>
</p>

<p align="center">
  <img src="docs/demo-gpu.png" alt="MyJava Studio Windows 11 Direct3D 11 GPU 左侧导航组件库实机截图" width="94%" />
</p>

<p align="center">
  <img src="docs/demo-forms.png" alt="MyJava 完整表单、验证码、评分与日历实机截图" width="46%" />
  <img src="docs/demo-dark.png" alt="MyJava Ocean Dark 暗黑主题与实时英文切换实机截图" width="46%" />
</p>

---

## 核心特性

- **纯 Java 25 FFM 跨平台渲染后端（零 JNI / 零 C 代码）**：
  - **Windows**：`Win32` + `Direct3D 11` + `Direct2D 1.1` + `DirectWrite`（ClearType 文本排版 + LRU COM 缓存）+ `DWM` 自定义无边框顶栏 + `UI Automation` 无障碍桥接。
  - **macOS**：`Cocoa (libobjc objc_msgSend)` + `Metal (CAMetalLayer)` + `CoreText` + `NSAccessibility` 纯 Java FFM 后端。
  - **Linux**：`XCB (libxcb)` + `Vulkan (libvulkan)` + `Pango/Cairo` + `AT-SPI` 纯 Java FFM 后端。
  - **无 GPU 降级**：内置纯 Java 抗锯齿 SDF CPU 软件光栅化器（`-Dmyjava.backend=cpu`）。
- **静置零帧（Idle: zero frames）**：状态未变更且无动画时，事件循环阻塞在系统消息队列（`GetMessageW` / `nextEventMatchingMask` / `xcb_wait_for_event`），静置 **0% CPU · 0 新增 GPU 帧**。
- **55+ 原生自绘 UI 组件库**：左侧分组导航 Studio 演示覆盖按钮与操作、高级表单（含验证、密码、步进器、OTP 验证码、双滑块区间、星级评分、月历选日、拾色器）、SplitPane/Accordion、数据表格（列排序）、TreeView、200 项虚拟化 ListView、BarChart/Sparkline/Timeline、Drawer、ToastHost、Popover/Tooltip 与 `Ctrl+K` 全局命令面板。
- **真实国际化（i18n）与多主题引擎**：
  - `I18n`：基于 UTF-8 `.properties` 资源包与响应式 `Signal<Locale>`，内置 `zh_CN` / `en_US` / `ja_JP` 三语无闪烁实时热切与 `{0}` 参数插值。
  - `ThemeManager`：内置 **6 套主题预设**（亮白靛蓝 / 暖纸玫红 / 清翠绿意 / 深邃暗夜 / 深海蔚蓝 / 高对比度）与实时自定义品牌主色（`withAccent`）。
- **深度内存优化**：结合 SerialGC + JDK 25 `UseCompactObjectHeaders` + DirectWrite 有界 LRU 缓存 + 共享可复用 `RecordingCanvas`，私有提交内存降低 **86.8%**。
- **一站式桌面打包（`myjava-cli`）**：一条命令生成零依赖 Fat JAR（513 KB）、矢量 `.ico` 图标、无黑框原生 GUI `MyJavaStudio.exe`（13.5 KB）与独立安装程序 `MyJavaStudio-Setup.exe`（676 KB），并附带 macOS `.app/.dmg` 与 Linux `.AppImage/.deb` 打包脚本。
- **双阶段验收**：支持免窗口 JUnit 5 无头测试（`myjava-test`）以及桌面仿真交互验收。

---

## 内存优化实测对比（Windows 11 GPU 实机）

| 指标 | 优化前（默认 JDK 25 参数） | 优化后（55+ 组件完整 Studio） | 降幅 |
| --- | --- | --- | --- |
| **Private Commit（私有提交内存）** | 654.6 MB | **86.1 MB** | **-86.8%** |
| **Working Set（物理常驻集）** | 187.2 MB | **106.9 MB** | **-42.9%** |
| **实时 JVM 活跃堆（Heap Used）** | ~42 MB | **3.5 – 5.4 MB** | **-88%** |
| **Fat JAR 体积（全 55+ 组件）** | — | **512.9 KB** | 0 外部 JAR 依赖 |

关键优化项：
1. **DirectWrite 有界 LRU 缓存**（`shapedCache` 256 / `layoutCache` 128 / `formatCache` 48），消除每帧 COM 文本布局重复创建与释放。
2. **`UiContext` 共享可复用 `RecordingCanvas`**，显著降低节点重录时的短生命周期对象分配。
3. **低内存桌面 JVM 配置**：`-XX:+UseSerialGC -XX:+UseCompactObjectHeaders -Xms8m -Xmx48m -XX:MinHeapFreeRatio=5 -XX:MaxHeapFreeRatio=15 -XX:ReservedCodeCacheSize=24m -XX:TieredStopAtLevel=1`。

---

## 工程模块结构（7 个子模块）

| 模块 | 职责说明 |
| --- | --- |
| `myjava-gfx` | 图形内核：`Canvas`、`DisplayList`、保留场景图 `Scene`、脏区追踪 `DamageTracker`、`FrameScheduler`、纯 Java SDF CPU 光栅化器、`MemoryMetrics` |
| `myjava-a11y` | 跨平台不可变无障碍语义树 `A11yTree`、增量 `A11yTreeDiff`、`A11yBridge` SPI |
| `myjava-platform` | 零 JNI JDK 25 FFM 原生后端：Windows（Win32/D3D11/D2D/DirectWrite/DWM/UIA）、macOS（Cocoa/Metal/CoreText/NSAccessibility）、Linux（XCB/Vulkan/Pango/AT-SPI）、Headless |
| `myjava-ui` | 55+ 原生组件、静态 DSL（`Ui.*`）、`Signal`/`Computed`、Flexbox、`I18n`（`.properties`）、`ThemeManager`（6 预设）、`FocusManager`、`Keymap` |
| `myjava-test` | 免窗口 JUnit 5 无头测试驱动 `UiTestHarness`（支持 A11y/testId 查询、键鼠仿真、静置 0 帧断言） |
| `myjava-demo` | 左侧分组导航 UI 组件库 Studio（8 大页面、三语切换、6 套主题、实时堆内存监控、全局 `Ctrl+K` 命令面板） |
| `myjava-cli` | 一站式桌面打包 CLI：Fat JAR、PNG-in-ICO 图标、原生 Win32 `.exe` 启动器、`Setup.exe` 安装包、Inno Setup `.iss` |

---

## 快速开始

> 环境要求：**JDK 25 LTS** 与 **Maven 3.6+**，无需安装任何 C/C++ 工具链。

```powershell
# 1. 运行全量 7 模块免窗口测试 + Windows 原生 FFM 冒烟测试
mvn clean test

# 2. 启动低内存 55+ 组件库 Studio（Direct3D 11 GPU 硬件加速）
mvn -pl myjava-demo exec:java

# 3. 一键打包 Windows 原生 .exe 与 Setup.exe 安装程序（输出至 dist/）
mvn -pl myjava-cli exec:java

# 4. 可选：强制使用内置纯 Java CPU 软件光栅化器（无 GPU 降级）
mvn -pl myjava-demo exec:java "-Dmyjava.backend=cpu"
```

### macOS 与 Linux 打包脚本

```bash
# macOS (.app + .dmg)
./packaging/package-macos.sh

# Linux (.AppImage / .deb)
./packaging/package-linux.sh
```

---

## 最小可运行示例

```java
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.i18n.I18n;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.ThemeManager;
import io.myjava.ui.theme.ThemePreset;
import static io.myjava.ui.Ui.*;

public class HelloMyJava {
    public static void main(String[] args) {
        var themes = new ThemeManager(ThemePreset.ROSE);
        var count = Signal.of(0);

        MyJavaApp.create("MyJava Studio", 960, 640)
            .customTitleBar(true)
            .theme(themes::current)
            .shortcut("Ctrl+D", "Toggle Theme", themes::toggleDark)
            .shortcut("Ctrl+L", "Cycle Locale", I18n::cycleLocale)
            .root(host -> column().widthFill().heightFill().children(
                titleBar(
                    row().gap(10).children(brandLogo(26), text("MyJava").semibold()),
                    text(() -> "Count: " + count.get()).semibold(),
                    button(I18n.t("ui.ok")).primary().compact().onClick(() -> count.update(v -> v + 1))
                ),
                card().padding(24).gap(12).children(
                    text("纯 Java 25 原生 GPU 桌面框架").title(),
                    text("零 JNI · 静置零帧 · 55+ 原生组件").secondary()
                )
            ))
            .run();
    }
}
```

## License

MIT License
