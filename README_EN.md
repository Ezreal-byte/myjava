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
  <a href="README.md">简体中文</a> | <strong>English</strong> ·
  <a href="https://ezreal-byte.github.io/myjava/"><strong>🌐 Official Website</strong></a> ·
  <a href="#quickstart"><strong>🚀 Quickstart</strong></a> ·
  <a href="#architecture"><strong>📐 Architecture</strong></a>
</p>

---

**MyJava** is a standalone native desktop application framework written in pure **Java 25 LTS** using the finalized **Foreign Function & Memory (FFM) API (`java.lang.foreign`)**.

MyJava handles native windowing (including custom frameless title bars), input, DirectWrite text shaping & IME, focus traversal, keymaps, Flexbox layout, 22+ native-drawn components, retained-scene GPU rendering, accessibility trees, and no-window headless testing — while your application stays focused purely on business logic.

<p align="center">
  <img src="docs/demo-gpu.png" alt="MyJava Studio — Windows 11 Direct3D 11 + Direct2D + DirectWrite GPU Capture" width="920" />
</p>

---

## Key Features

- **Java-first, zero boilerplate**: Declare your entire UI tree, reactive state (`Signal<T>` / `Computed<T>`), theme tokens, focus rules, and keyboard shortcuts in plain Java 25. No XML, no FXML, no CSS runtime, no JavaScript bridge.
- **Direct system APIs via JDK 25 FFM (Zero JNI)**: Calls `user32`, `gdi32`, `imm32`, `dwmapi`, `d3d11`, `dxgi`, `d2d1`, `dwrite`, and `uiautomationcore` directly from Java with **zero C glue code** and **zero external runtime JARs**.
- **GPU-native with built-in CPU fallback**: Renders directly onto a hardware **Direct3D 11 + DXGI Flip-Model SwapChain + Direct2D 1.1 + DirectWrite** pipeline on Windows 11, and falls back (or switches via `-Dmyjava.backend=cpu`) to a built-in pure-Java SDF **CPU rasterizer**.
- **Idle: zero frames**: Retained `SceneNode`s cache immutable `DisplayList`s and track dirty damage regions (`DamageTracker`). When nothing changes and no animation is active, the Win32 event loop sleeps inside `GetMessageW` — consuming **0% CPU and 0 GPU frames**.
- **Custom frameless title bar out of the box**: `.customTitleBar(true)` + `titleBar(left, center, right)` replaces default OS chrome while preserving Windows 11 DWM rounded corners, drop shadows, Aero Snap dragging (`HTCAPTION`), double-click maximize, and 8-edge resize borders (`WM_NCHITTEST`).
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

---

## Quickstart

**Requirements**: **JDK 25 LTS** + **Maven 3.6+**.

```powershell
# 1. Run full no-window test suite + Windows FFM smoke tests
mvn clean test

# 2. Launch bilingual Showcase Demo (Direct3D 11 + Direct2D + DirectWrite GPU)
mvn -pl myjava-demo exec:java

# 3. Launch with built-in Pure-Java CPU Rasterizer (No-GPU fallback)
mvn -pl myjava-demo exec:java -Dmyjava.backend=cpu

# 4. Preview bilingual official website locally
jwebserver -p 8080 -d website
```

---

## License

Apache-2.0
