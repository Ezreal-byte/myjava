<p align="center">
  <img src="docs/logo.svg" alt="MyJava Logo" width="88" height="88" />
</p>

<h1 align="center">MyJava</h1>

<p align="center">
  <strong>A pure Java 25, GPU-native desktop UI framework — zero JNI, no WebView, zero frames when idle.</strong>
</p>

<p align="center">
  <code>Java-first</code> · <code>GPU-native</code> · <code>No WebView</code> · <code>Zero JNI</code> · <code>Idle: zero frames</code> · <code>0 runtime deps</code>
</p>

<p align="center">
  <a href="https://ezreal-byte.github.io/myjava/"><strong>🌐 Official Website</strong></a> ·
  <a href="#quickstart"><strong>🚀 Quickstart</strong></a> ·
  <a href="#architecture"><strong>📐 Architecture</strong></a>
</p>

---

**MyJava** is a standalone native desktop application framework written in pure **Java 25 LTS** using the finalized **Foreign Function & Memory (FFM) API (`java.lang.foreign`)**, inspired by [Viva](https://github.com/vivaui/viva) and [Mygo](https://github.com/egoist/mygo).

MyJava handles windowing (including custom frameless title bars), input, DirectWrite text shaping & IME, focus traversal, keymaps, Flexbox layout, 22+ native-drawn components, retained-scene GPU rendering, accessibility trees, and no-window headless testing — while your application stays focused purely on business logic.

<p align="center">
  <img src="docs/demo-gpu.png" alt="MyJava Studio — Windows 11 Direct3D 11 + Direct2D + DirectWrite GPU Capture" width="920" />
</p>

---

## Why MyJava?

- **Java-first, zero boilerplate**: Declare your entire UI tree, reactive state (`Signal<T>` / `Computed<T>`), theme tokens, focus rules, and keyboard shortcuts in plain Java 25. No XML, no FXML, no CSS runtime, no JavaScript bridge.
- **Direct system APIs via JDK 25 FFM (Zero JNI)**: Calls `user32`, `gdi32`, `imm32`, `dwmapi`, `d3d11`, `dxgi`, `d2d1`, `dwrite`, and `uiautomationcore` directly from Java with **zero C glue code** and **zero external runtime JARs**.
- **GPU-native with built-in CPU fallback**: Renders directly onto a hardware **Direct3D 11 + DXGI Flip-Model SwapChain + Direct2D 1.1 + DirectWrite** pipeline on Windows 11, and automatically falls back (or switches via `-Dmyjava.backend=cpu`) to a built-in pure-Java SDF **CPU rasterizer**.
- **Idle: zero frames**: Retained `SceneNode`s cache immutable `DisplayList`s and track dirty damage regions (`DamageTracker`). When nothing changes and no animation is running, the Win32 event loop sleeps inside `GetMessageW` — consuming **0% CPU and 0 GPU frames**.
- **Custom frameless title bar out of the box**: `.customTitleBar(true)` + `titleBar(left, center, right)` removes the default OS chrome while preserving Windows 11 DWM rounded corners, drop shadows, Aero Snap dragging (`HTCAPTION`), double-click maximize, and 8-edge resize borders (`WM_NCHITTEST`).
- **Accessibility-first & Headless-testable**: Every frame produces an immutable `A11yTree` + incremental `A11yTreeDiff` bridged to Windows UI Automation (`WM_GETOBJECT`), and `myjava-test` runs full JUnit 5 UI tests **without opening any OS window**.

---

## Architecture

```text
Your Application                         MYJAVA FRAMEWORK (Pure Java 25)                    Operating System
────────────────                         ───────────────────────────────                    ────────────────
┌─────────────────────────┐              ┌─────────────────────────────────────────┐        ┌─────────────────────────────────┐
│ Java app                │              │ myjava-gfx                              │        │ Windows (Implemented via FFM)   │
│ ui · 22+ components     │   Declare    │ Canvas · Retained scene · Text shaping  │ Direct │ Win32 · Direct3D 11 · Direct2D  │
│ Theme · Focus · Keymap  │  UI in Java  │ Idle: zero frames                       │ system │ DirectWrite · DWM · UIA         │
│ Custom TitleBar · Logo  │ ───────────▶ ├──────────────┬───────────┬──────────────┤  APIs  ├─────────────────────────────────┤
├─────────────────────────┤              │ Native window│ Headless  │ CPU Raster   │ ◀────▶ │ macOS (SPI Reserved)            │
│ mvn test (JUnit 5)      │              ├──────────────┴───────────┴──────────────┤        │ Cocoa · Metal · CoreText        │
│ No window needed        │              │ myjava-a11y (Accessibility tree)        │        ├─────────────────────────────────┤
└─────────────────────────┘              │ UI Automation · NSA11y SPI · AT-SPI SPI │        │ Linux (SPI Reserved)            │
                                         └─────────────────────────────────────────┘        │ XCB · Vulkan · Pango / Cairo    │
                                                                                            ├─────────────────────────────────┤
                                                                                            │ No GPU (Implemented)            │
                                                                                            │ Built-in Java CPU rasterizer    │
                                                                                            └─────────────────────────────────┘
```

### Separation of Concerns

| Layer | Responsibility |
| :--- | :--- |
| **MyJava Framework** | Native window lifecycle, custom frameless chrome, DPI scaling, mouse/keyboard/IME input, focus rings, keymap dispatch, Flexbox layout, retained scene graph, GPU/CPU rendering, accessibility tree & headless test harness |
| **Your Application** | Reactive `Signal` state, domain models, networking/storage, declarative UI composition |

---

## Quickstart

**Requirements**: **JDK 25 LTS** + **Maven 3.6+** (zero native toolchains or C compilers required).

### 1. Run the Full Test Suite (No Window Needed)

```powershell
mvn clean test
```

Runs graphics kernel tests, accessibility diff tests, Windows 11 live FFM DirectWrite & Direct3D 11/Direct2D smoke tests, and end-to-end headless UI tests across all 22+ components.

### 2. Launch the Interactive Showcase Demo (GPU Mode)

```powershell
mvn -pl myjava-demo exec:java
```

### 3. Launch with Built-in Pure-Java CPU Rasterizer (No-GPU Fallback)

```powershell
mvn -pl myjava-demo exec:java -Dmyjava.backend=cpu
```

### 4. Preview the Official Website (`website/`)

```powershell
jwebserver -p 8080 -d website
```

---

## Minimal Example

```java
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import static io.myjava.ui.Ui.*;

public class HelloApp {
    public static void main(String[] args) {
        var count = Signal.of(0);
        var dark = Signal.of(false);

        MyJavaApp.create("Hello MyJava", 760, 480)
                .customTitleBar(true)
                .theme(() -> dark.get() ? Theme.dark() : Theme.light())
                .shortcut("Ctrl+D", "Toggle Theme", () -> dark.update(v -> !v))
                .root(
                        column().widthFill().heightFill().children(
                                titleBar(
                                        row().gap(10).children(brandLogo(28), text("Hello MyJava").semibold()),
                                        null,
                                        toggleSwitch(dark, "Dark")
                                ),
                                column().padding(28).gap(16).children(
                                        text(() -> "Count: " + count.get()).title(),
                                        row().gap(10).children(
                                                button("Increment").primary().onClick(() -> count.update(v -> v + 1)),
                                                button("Reset").ghost().onClick(() -> count.set(0))
                                        )
                                )
                        )
                )
                .run();
    }
}
```

### Headless Testing (No Window Required)

```java
@Test
void counterObeysIdleZeroFrames() {
    try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
        test.assertTextPresent("Welcome back, Alex Chen");
        test.assertIdleZeroFrames(); // Guaranteed 0 frames rendered while idle

        test.findByTestId("btn-primary").click();
        test.assertTextPresent("Clicks: 1");

        test.shortcut("Ctrl+D");     // Global keymap shortcut
        test.findByTestId("win-maximize").click();
        assertTrue(test.window().isMaximized());
        test.assertIdleZeroFrames();
    }
}
```

---

## Performance & Design Budgets

| Invariant | Target / Current Status |
| :--- | :--- |
| **Idle Rendering** | `0 frames/sec` — event loop sleeps on OS `GetMessageW`, `0%` idle CPU/GPU |
| **Core Runtime Dependencies** | `0` third-party JARs (pure JDK 25 standard library; JUnit 5 is `test`-only) |
| **Native Glue** | `0` lines of C/C++ or JNI (`java.lang.foreign` FFM only) |
| **HiDPI Text & Vectors** | Per-Monitor V2 DPI aware, hardware ClearType via DirectWrite + Direct2D 1.1 |
| **List Virtualization** | `O(visible)` row rendering in `ListView` |

---

## Module Map

| Module | Purpose |
| :--- | :--- |
| [`myjava-gfx`](myjava-gfx) | Geometry/paint primitives, `Canvas`, immutable `DisplayList`, retained `Scene`/`SceneNode`, `DamageTracker`, `FrameScheduler`, `TextShaper`, built-in SDF `CpuRasterizer` |
| [`myjava-a11y`](myjava-a11y) | Platform-independent `A11yTree`, `A11yNode`, `A11yRole`, `A11yState`, incremental `A11yTreeDiff`, `A11yBridge` SPI |
| [`myjava-platform`](myjava-platform) | `PlatformBackend` SPI, Windows 11 FFM (`Win32`, `DWM`, `Direct3D 11`, `Direct2D 1.1`, `DirectWrite`, `UI Automation`, `GDI CPU`), `Headless` backend, macOS & Linux SPI stubs |
| [`myjava-ui`](myjava-ui) | `Signal`/`Computed`, Flexbox layout, Light/Dark `Theme`, `FocusManager`, `Keymap`, `UiHost`, `MyJavaApp`, 22+ components (`TitleBar`, `BrandLogo`, `Button`, `TextInput`, `TextArea`, `Checkbox`, `Switch`, `RadioGroup`, `Slider`, `ProgressBar`, `Select`, `Tabs`, `ScrollView`, `ListView`, `Dialog`, `Card`, `Badge`, etc.) |
| [`myjava-test`](myjava-test) | `UiTestHarness` no-window JUnit 5 test driver & PPM pixel snapshot exporter |
| [`myjava-demo`](myjava-demo) | `MyJava Studio` interactive showcase desktop application |
| [`website`](website) | Pure-white Viva-style official static website (`index.html`, `styles.css`, `app.js`, `assets/logo.svg`) |

---

## Platform Support Status

| Platform | Window & Chrome | GPU Rendering | Text Shaping | Accessibility | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **Windows 10/11 (x64)** | Win32 + DWM Custom TitleBar | Direct3D 11 + Direct2D 1.1 | DirectWrite (ClearType) | UI Automation (`WM_GETOBJECT`) | **Implemented (FFM)** |
| **No-GPU / Headless** | Win32 GDI / HeadlessWindow | Built-in Java SDF CPU Rasterizer | FallbackTextShaper | In-memory `A11yTree` | **Implemented** |
| **macOS** | Cocoa (`PlatformBackend` SPI) | Metal | CoreText | NSAccessibility | SPI Reserved |
| **Linux** | XCB / Wayland (`PlatformBackend` SPI) | Vulkan | Pango / Cairo | AT-SPI | SPI Reserved |

---

## License

Apache-2.0
