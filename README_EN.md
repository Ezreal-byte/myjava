<p align="center">
  <img src="docs/logo.svg" alt="MyJava Logo" width="84" height="84" />
</p>

<h1 align="center">MyJava</h1>

<p align="center">
  <strong>Pure Java 25 GPU-Native Desktop UI Framework</strong><br />
  Zero JNI · No WebView · 0 Core Runtime Deps · 55+ Native Widgets · Idle: Zero Frames · 86 MB Private RAM · One-Click .exe / Setup
</p>

<p align="center">
  <a href="https://ezreal-byte.github.io/myjava/"><strong>Official Website (Live)</strong></a> ·
  <a href="README.md"><strong>简体中文 README</strong></a>
</p>

<p align="center">
  <img src="docs/demo-gpu.png" alt="MyJava Studio Windows 11 Direct3D 11 GPU Left-Sidebar Component Library" width="94%" />
</p>

<p align="center">
  <img src="docs/demo-forms.png" alt="MyJava Forms, OTP, Rating & DatePicker Capture" width="46%" />
  <img src="docs/demo-dark.png" alt="MyJava Ocean Dark Theme & Live English Locale Capture" width="46%" />
</p>

---

## Highlights

- **Pure Java 25 FFM Cross-Platform Backends (Zero JNI / Zero C Glue)**:
  - **Windows**: `Win32` + `Direct3D 11` + `Direct2D 1.1` + `DirectWrite` (ClearType shaping + bounded LRU COM cache) + `DWM` custom frameless title bar + `UI Automation` COM bridge.
  - **macOS**: `Cocoa (libobjc objc_msgSend)` + `Metal (CAMetalLayer)` + `CoreText` + `NSAccessibility` pure-Java FFM backend.
  - **Linux**: `XCB (libxcb)` + `Vulkan (libvulkan)` + `Pango/Cairo` + `AT-SPI` pure-Java FFM backend.
  - **No-GPU Fallback**: Built-in pure-Java anti-aliased SDF CPU software rasterizer (`-Dmyjava.backend=cpu`).
- **Idle: Zero Frames**: When no `Signal` changes and no animation runs, the native event loop sleeps (`GetMessageW` / `nextEventMatchingMask` / `xcb_wait_for_event`) at **0% CPU and 0 GPU frames**.
- **55+ Native GPU Components**: Showcased in a Left-Sidebar Component Library Studio spanning Buttons & Actions, Rich Forms (`FormField`, `TextInput`, `SearchInput`, `NumberInput`, `OtpInput`, `RangeSlider`, `Rating`, `ColorPicker`, `DatePicker`), `SplitPane`, `Accordion`, sortable `Table`, `TreeView`, 200-item virtualized `ListView`, `BarChart`, `Sparkline`, `Timeline`, `Drawer`, `ToastHost`, `Popover`, `Tooltip`, and `Ctrl+K` `CommandPalette`.
- **Real UTF-8 `.properties` I18n & 6-Preset `ThemeManager`**:
  - Reactive `Signal<Locale>` switching (`zh_CN`, `en_US`, `ja_JP`) with `{0}` parameter formatting and zero restart.
  - 6 curated presets (`LIGHT`, `ROSE`, `EMERALD`, `DARK`, `OCEAN_DARK`, `HIGH_CONTRAST`) + live `withAccent(Color)`.
- **Engineered for Low Memory**: SerialGC + JDK 25 `UseCompactObjectHeaders` + DirectWrite LRU cache + reusable `RecordingCanvas` cut Private Commit by **86.8%**.
- **One-Stop Packaging (`myjava-cli`)**: Builds a 513 KB zero-dep Fat JAR, vector `.ico`, 13.5 KB native Windows GUI `MyJavaStudio.exe`, and 676 KB standalone `MyJavaStudio-Setup.exe` installer, plus macOS `.app/.dmg` and Linux `.AppImage/.deb` scripts.
- **Headless JUnit 5 Testing (`myjava-test`)**: Full accessibility-tree E2E tests and `assertIdleZeroFrames()` with zero native windows.

---

## Measured Memory Benchmark (Live Windows 11 GPU Window)

| Metric | Default JDK 25 JVM | Tuned MyJava Studio (55+ Widgets) | Reduction |
| --- | --- | --- | --- |
| **Private Commit** | 654.6 MB | **86.1 MB** | **-86.8%** |
| **Working Set** | 187.2 MB | **106.9 MB** | **-42.9%** |
| **Live JVM Heap Used** | ~42 MB | **3.5 – 5.4 MB** | **-88%** |
| **Zero-Dep Fat JAR** | — | **512.9 KB** | 0 runtime JARs |

---

## Quickstart

> Requirements: **JDK 25 LTS** and **Maven 3.6+** — no C/C++ toolchain needed.

```powershell
# 1. Run full 7-module headless test suite & Win32 FFM smoke tests
mvn clean test

# 2. Launch the 55+ Component Library Studio on Direct3D 11 GPU
mvn -pl myjava-demo exec:java

# 3. Package standalone Windows .exe & Setup.exe installer into dist/
mvn -pl myjava-cli exec:java

# 4. Optional: Force pure-Java CPU SDF software rasterizer
mvn -pl myjava-demo exec:java "-Dmyjava.backend=cpu"
```

### macOS & Linux Packaging

```bash
./packaging/package-macos.sh   # Builds .app bundle & .dmg
./packaging/package-linux.sh   # Builds AppDir / .AppImage & .deb
```

## License

MIT License
