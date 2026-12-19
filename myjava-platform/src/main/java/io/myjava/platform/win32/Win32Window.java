package io.myjava.platform.win32;

import io.myjava.a11y.A11yBridge;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.CursorType;
import io.myjava.platform.GraphicsSurface;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.KeyModifiers;
import io.myjava.platform.MouseButton;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.WindowConfig;
import io.myjava.platform.WindowListener;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Pure Java 25 FFM Win32 Native Window with Direct3D 11/Direct2D GPU rendering (or CPU fallback),
 * Per-Monitor V2 HiDPI, IME composition positioning, and Windows UI Automation bridge.
 */
public final class Win32Window implements NativeWindow {
    private static final AtomicInteger CLASS_SEQ = new AtomicInteger(1);

    private final Arena windowArena = Arena.ofShared();
    private final MemorySegment hwnd;
    private final WindowConfig config;
    private final GraphicsSurface surface;
    private final Win32UiaBridge uiaBridge;
    private final AtomicBoolean framePending = new AtomicBoolean(true);

    private volatile WindowListener listener;
    private float dpiScale = 1.0f;
    private float logicalWidth;
    private float logicalHeight;
    private CursorType currentCursor = CursorType.DEFAULT;
    private boolean closed = false;

    public Win32Window(WindowConfig config, DirectWriteTextShaper textShaper, boolean forceCpu) {
        this.config = config;
        this.logicalWidth = config.width();
        this.logicalHeight = config.height();

        try {
            MemorySegment hInstance = (MemorySegment) Win32Native.GetModuleHandleW.invokeExact(MemorySegment.NULL);
            String className = "MyJavaWindowClass_" + CLASS_SEQ.getAndIncrement();
            MemorySegment classNameW = ComSupport.utf16(windowArena, className);
            MemorySegment titleW = ComSupport.utf16(windowArena, config.title());

            MethodHandle wndProcHandle = MethodHandles.lookup().findVirtual(
                    Win32Window.class, "wndProc",
                    MethodType.methodType(long.class, MemorySegment.class, int.class, long.class, long.class)
            ).bindTo(this);
            MemorySegment wndProcStub = Linker.nativeLinker().upcallStub(
                    wndProcHandle,
                    FunctionDescriptor.of(JAVA_LONG, ADDRESS, JAVA_INT, JAVA_LONG, JAVA_LONG),
                    windowArena);

            MemorySegment arrowCursor = (MemorySegment) Win32Native.LoadCursorW.invokeExact(
                    MemorySegment.NULL, MemorySegment.ofAddress(Win32Native.IDC_ARROW));

            // WNDCLASSEXW (80 bytes on x64)
            MemorySegment wc = windowArena.allocate(80, 8);
            wc.set(JAVA_INT, 0, 80);
            wc.set(JAVA_INT, 4, Win32Native.CS_HREDRAW | Win32Native.CS_VREDRAW | Win32Native.CS_DBLCLKS);
            wc.set(ADDRESS, 8, wndProcStub);
            wc.set(ADDRESS, 24, hInstance);
            wc.set(ADDRESS, 40, arrowCursor);
            wc.set(ADDRESS, 64, classNameW);

            short atom = (short) Win32Native.RegisterClassExW.invokeExact(wc);
            if (atom == 0) {
                throw new IllegalStateException("RegisterClassExW failed");
            }

            int style = Win32Native.WS_OVERLAPPEDWINDOW;
            if (!config.resizable()) {
                style &= ~(Win32Native.WS_THICKFRAME | Win32Native.WS_MAXIMIZEBOX);
            }

            this.hwnd = (MemorySegment) Win32Native.CreateWindowExW.invokeExact(
                    0, classNameW, titleW, style,
                    Win32Native.CW_USEDEFAULT, Win32Native.CW_USEDEFAULT,
                    config.width(), config.height(),
                    MemorySegment.NULL, MemorySegment.NULL, hInstance, MemorySegment.NULL);
            if (ComSupport.isNull(hwnd)) {
                throw new IllegalStateException("CreateWindowExW failed");
            }

            // Query initial DPI and resize window to physical pixels matching logical config size (clamped to 92% of screen)
            this.dpiScale = queryDpiScale();
            int screenW = (int) Win32Native.GetSystemMetrics.invokeExact(0); // SM_CXSCREEN
            int screenH = (int) Win32Native.GetSystemMetrics.invokeExact(1); // SM_CYSCREEN
            int targetPxW = Math.round(config.width() * dpiScale);
            int targetPxH = Math.round(config.height() * dpiScale);
            if (screenW > 0) targetPxW = Math.min(targetPxW, (int) (screenW * 0.92f));
            if (screenH > 0) targetPxH = Math.min(targetPxH, (int) (screenH * 0.90f));
            int posX = screenW > 0 ? Math.max(20, (screenW - targetPxW) / 2) : 60;
            int posY = screenH > 0 ? Math.max(20, (screenH - targetPxH) / 2) : 40;
            int _swp = (int) Win32Native.SetWindowPos.invokeExact(
                    hwnd, MemorySegment.NULL, posX, posY, targetPxW, targetPxH,
                    0x0004 /* SWP_NOZORDER */ | (config.customTitleBar() ? 0x0020 /* SWP_FRAMECHANGED */ : 0));

            if (config.customTitleBar()) {
                enableWindows11FramelessShadow();
            }

            int[] clientPx = queryClientPixelSize();
            this.logicalWidth = Math.max(1f, clientPx[0] / dpiScale);
            this.logicalHeight = Math.max(1f, clientPx[1] / dpiScale);

            // Create GPU surface (D3D11 + Direct2D 1.1) or fallback to built-in CPU rasterizer
            GraphicsSurface chosen;
            if (forceCpu || textShaper == null) {
                chosen = new GdiCpuSurface(hwnd, clientPx[0], clientPx[1]);
            } else {
                try {
                    chosen = new D3D11GpuSurface(hwnd, clientPx[0], clientPx[1], dpiScale, textShaper);
                } catch (Throwable gpuError) {
                    System.err.println("[MyJava] GPU init failed (" + gpuError.getMessage() + "), falling back to CPU rasterizer.");
                    chosen = new GdiCpuSurface(hwnd, clientPx[0], clientPx[1]);
                }
            }
            this.surface = chosen;
            this.uiaBridge = new Win32UiaBridge(hwnd);
        } catch (RuntimeException e) {
            windowArena.close();
            throw e;
        } catch (Throwable t) {
            windowArena.close();
            throw new RuntimeException("Failed to create Win32Window", t);
        }
    }

    public MemorySegment hwnd() {
        return hwnd;
    }

    @Override
    public void setListener(WindowListener listener) {
        this.listener = listener;
    }

    @Override
    public void show() {
        try {
            int _s = (int) Win32Native.ShowWindow.invokeExact(hwnd, Win32Native.SW_SHOW);
            int _u = (int) Win32Native.UpdateWindow.invokeExact(hwnd);
            requestFrame();
        } catch (Throwable ignored) {}
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            try {
                int _d = (int) Win32Native.DestroyWindow.invokeExact(hwnd);
            } catch (Throwable ignored) {}
            uiaBridge.close();
            surface.close();
            windowArena.close();
        }
    }

    @Override
    public void setTitle(String title) {
        try (Arena scratch = Arena.ofConfined()) {
            int _t = (int) Win32Native.SetWindowTextW.invokeExact(hwnd, ComSupport.utf16(scratch, title));
        } catch (Throwable ignored) {}
    }

    @Override
    public Size logicalSize() {
        return new Size(logicalWidth, logicalHeight);
    }

    @Override
    public float dpiScale() {
        return dpiScale;
    }

    @Override
    public void requestFrame() {
        if (closed) return;
        if (framePending.compareAndSet(false, true)) {
            try {
                int _p = (int) Win32Native.PostMessageW.invokeExact(hwnd, Win32Native.WM_APP_WAKE, 0L, 0L);
            } catch (Throwable ignored) {}
        }
    }

    @Override
    public void setCursor(CursorType cursor) {
        this.currentCursor = cursor == null ? CursorType.DEFAULT : cursor;
        applyWin32Cursor();
    }

    private void applyWin32Cursor() {
        long idc = switch (currentCursor) {
            case DEFAULT -> Win32Native.IDC_ARROW;
            case POINTER -> Win32Native.IDC_HAND;
            case TEXT -> Win32Native.IDC_IBEAM;
            case RESIZE_H -> Win32Native.IDC_SIZEWE;
            case RESIZE_V -> Win32Native.IDC_SIZENS;
            case NOT_ALLOWED -> Win32Native.IDC_NO;
        };
        try {
            MemorySegment hCursor = (MemorySegment) Win32Native.LoadCursorW.invokeExact(
                    MemorySegment.NULL, MemorySegment.ofAddress(idc));
            MemorySegment _prev = (MemorySegment) Win32Native.SetCursor.invokeExact(hCursor);
        } catch (Throwable ignored) {}
    }

    @Override
    public void setImePosition(float logicalX, float logicalY) {
        if (Win32Native.ImmGetContext == null || Win32Native.ImmSetCompositionWindow == null) return;
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment himc = (MemorySegment) Win32Native.ImmGetContext.invokeExact(hwnd);
            if (!ComSupport.isNull(himc)) {
                try {
                    // COMPOSITIONFORM (28 bytes): dwStyle(0)=CFS_POINT(2), ptCurrentPos.x(4), ptCurrentPos.y(8)
                    MemorySegment cf = scratch.allocate(28, 4);
                    cf.set(JAVA_INT, 0, 2);
                    cf.set(JAVA_INT, 4, Math.round(logicalX * dpiScale));
                    cf.set(JAVA_INT, 8, Math.round(logicalY * dpiScale));
                    int _s = (int) Win32Native.ImmSetCompositionWindow.invokeExact(himc, cf);
                } finally {
                    int _r = (int) Win32Native.ImmReleaseContext.invokeExact(hwnd, himc);
                }
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void minimize() {
        try {
            int _s = (int) Win32Native.ShowWindow.invokeExact(hwnd, Win32Native.SW_MINIMIZE);
        } catch (Throwable ignored) {}
    }

    @Override
    public void toggleMaximize() {
        try {
            int cmd = isMaximized() ? Win32Native.SW_RESTORE : Win32Native.SW_MAXIMIZE;
            int _s = (int) Win32Native.ShowWindow.invokeExact(hwnd, cmd);
            requestFrame();
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean isMaximized() {
        try {
            return (int) Win32Native.IsZoomed.invokeExact(hwnd) != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void startDragMove() {
        try {
            int _r = (int) Win32Native.ReleaseCapture.invokeExact();
            long _s = (long) Win32Native.SendMessageW.invokeExact(
                    hwnd, Win32Native.WM_NCLBUTTONDOWN, Win32Native.HTCAPTION, 0L);
        } catch (Throwable ignored) {}
    }

    private void enableWindows11FramelessShadow() {
        try (Arena scratch = Arena.ofConfined()) {
            if (Win32Native.DwmExtendFrameIntoClientArea != null) {
                // MARGINS { 0, 0, 1, 0 } preserves crisp DWM drop shadow on frameless windows
                MemorySegment margins = scratch.allocate(16, 4);
                margins.set(JAVA_INT, 0, 0);
                margins.set(JAVA_INT, 4, 0);
                margins.set(JAVA_INT, 8, 1);
                margins.set(JAVA_INT, 12, 0);
                int _hr = (int) Win32Native.DwmExtendFrameIntoClientArea.invokeExact(hwnd, margins);
            }
            if (Win32Native.DwmSetWindowAttribute != null) {
                // DWMWA_WINDOW_CORNER_PREFERENCE = 33, DWMWCP_ROUND = 2
                MemorySegment pref = scratch.allocate(JAVA_INT);
                pref.set(JAVA_INT, 0, 2);
                int _hr = (int) Win32Native.DwmSetWindowAttribute.invokeExact(hwnd, 33, pref, 4);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public String rendererName() {
        return surface.backendName();
    }

    @Override
    public boolean isGpuAccelerated() {
        return surface.isGpuAccelerated();
    }

    @Override
    public A11yBridge a11yBridge() {
        return uiaBridge;
    }

    private float queryDpiScale() {
        if (Win32Native.GetDpiForWindow != null) {
            try {
                int dpi = (int) Win32Native.GetDpiForWindow.invokeExact(hwnd);
                if (dpi > 0) return dpi / 96.0f;
            } catch (Throwable ignored) {}
        }
        return 1.0f;
    }

    private int[] queryClientPixelSize() {
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment rc = scratch.allocate(16, 4);
            int _ok = (int) Win32Native.GetClientRect.invokeExact(hwnd, rc);
            int w = Math.max(1, rc.get(JAVA_INT, 8) - rc.get(JAVA_INT, 0));
            int h = Math.max(1, rc.get(JAVA_INT, 12) - rc.get(JAVA_INT, 4));
            return new int[]{w, h};
        } catch (Throwable t) {
            return new int[]{config.width(), config.height()};
        }
    }

    private void renderNow() {
        if (closed || listener == null) return;
        framePending.set(false);
        Canvas canvas = surface.beginFrame(logicalWidth, logicalHeight, dpiScale);
        try {
            listener.onRender(canvas, logicalSize(), dpiScale);
        } finally {
            surface.endFrame();
        }
    }

    private static KeyModifiers currentModifiers() {
        return new KeyModifiers(
                Win32Native.isKeyDown(Win32Native.VK_CONTROL),
                Win32Native.isKeyDown(Win32Native.VK_SHIFT),
                Win32Native.isKeyDown(Win32Native.VK_MENU),
                false
        );
    }

    private float mouseX(long lParam) {
        return ((short) (lParam & 0xFFFF)) / dpiScale;
    }

    private float mouseY(long lParam) {
        return ((short) ((lParam >>> 16) & 0xFFFF)) / dpiScale;
    }

    @SuppressWarnings("unused")
    private long wndProc(MemorySegment hWnd, int msg, long wParam, long lParam) {
        try {
            switch (msg) {
                case Win32Native.WM_ERASEBKGND -> {
                    return 1L;
                }
                case Win32Native.WM_NCCALCSIZE -> {
                    if (config.customTitleBar() && wParam != 0L) {
                        if (isMaximized()) {
                            // Inset maximized border slightly so frameless content aligns cleanly with monitor work area
                            int pad = Math.round(7f * dpiScale);
                            MemorySegment rect = MemorySegment.ofAddress(lParam).reinterpret(16);
                            rect.set(JAVA_INT, 0, rect.get(JAVA_INT, 0) + pad);
                            rect.set(JAVA_INT, 4, rect.get(JAVA_INT, 4) + pad);
                            rect.set(JAVA_INT, 8, rect.get(JAVA_INT, 8) - pad);
                            rect.set(JAVA_INT, 12, rect.get(JAVA_INT, 12) - pad);
                        }
                        return 0L;
                    }
                }
                case Win32Native.WM_NCHITTEST -> {
                    if (config.customTitleBar() && config.resizable() && !isMaximized()) {
                        int sx = (short) (lParam & 0xFFFF);
                        int sy = (short) ((lParam >>> 16) & 0xFFFF);
                        try (Arena scratch = Arena.ofConfined()) {
                            MemorySegment wr = scratch.allocate(16, 4);
                            int _ok = (int) Win32Native.GetWindowRect.invokeExact(hwnd, wr);
                            int left = wr.get(JAVA_INT, 0);
                            int top = wr.get(JAVA_INT, 4);
                            int right = wr.get(JAVA_INT, 8);
                            int bottom = wr.get(JAVA_INT, 12);
                            int border = Math.round(6f * dpiScale);
                            boolean onL = sx < left + border;
                            boolean onR = sx >= right - border;
                            boolean onT = sy < top + border;
                            boolean onB = sy >= bottom - border;
                            if (onT && onL) return Win32Native.HTTOPLEFT;
                            if (onT && onR) return Win32Native.HTTOPRIGHT;
                            if (onB && onL) return Win32Native.HTBOTTOMLEFT;
                            if (onB && onR) return Win32Native.HTBOTTOMRIGHT;
                            if (onL) return Win32Native.HTLEFT;
                            if (onR) return Win32Native.HTRIGHT;
                            if (onT) return Win32Native.HTTOP;
                            if (onB) return Win32Native.HTBOTTOM;
                        }
                        return Win32Native.HTCLIENT;
                    }
                }
                case Win32Native.WM_PAINT -> {
                    try (Arena scratch = Arena.ofConfined()) {
                        MemorySegment ps = scratch.allocate(80, 8);
                        MemorySegment _hdc = (MemorySegment) Win32Native.BeginPaint.invokeExact(hWnd, ps);
                        renderNow();
                        int _e = (int) Win32Native.EndPaint.invokeExact(hWnd, ps);
                    }
                    return 0L;
                }
                case Win32Native.WM_APP_WAKE -> {
                    if (framePending.get()) {
                        int _inv = (int) Win32Native.InvalidateRect.invokeExact(hWnd, MemorySegment.NULL, 0);
                    }
                    return 0L;
                }
                case Win32Native.WM_SIZE -> {
                    int pxW = (int) (lParam & 0xFFFF);
                    int pxH = (int) ((lParam >>> 16) & 0xFFFF);
                    if (pxW > 0 && pxH > 0) {
                        logicalWidth = pxW / dpiScale;
                        logicalHeight = pxH / dpiScale;
                        if (surface != null) {
                            surface.resize(pxW, pxH);
                        }
                        emit(new InputEvent.WindowResize(logicalWidth, logicalHeight, dpiScale));
                        framePending.set(true);
                        int _inv = (int) Win32Native.InvalidateRect.invokeExact(hWnd, MemorySegment.NULL, 0);
                    }
                    return 0L;
                }
                case Win32Native.WM_DPICHANGED -> {
                    int newDpi = (int) (wParam & 0xFFFF);
                    if (newDpi > 0) {
                        dpiScale = newDpi / 96.0f;
                        int[] px = queryClientPixelSize();
                        logicalWidth = px[0] / dpiScale;
                        logicalHeight = px[1] / dpiScale;
                        emit(new InputEvent.WindowResize(logicalWidth, logicalHeight, dpiScale));
                        framePending.set(true);
                        int _inv = (int) Win32Native.InvalidateRect.invokeExact(hWnd, MemorySegment.NULL, 0);
                    }
                    return 0L;
                }
                case Win32Native.WM_GETMINMAXINFO -> {
                    MemorySegment mmi = MemorySegment.ofAddress(lParam).reinterpret(40);
                    mmi.set(JAVA_INT, 24, Math.round(config.minWidth() * dpiScale));
                    mmi.set(JAVA_INT, 28, Math.round(config.minHeight() * dpiScale));
                    return 0L;
                }
                case Win32Native.WM_SETCURSOR -> {
                    if ((lParam & 0xFFFF) == 1) { // HTCLIENT
                        applyWin32Cursor();
                        return 1L;
                    }
                }
                case Win32Native.WM_MOUSEMOVE -> {
                    emit(new InputEvent.MouseMove(mouseX(lParam), mouseY(lParam), currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_LBUTTONDOWN -> {
                    MemorySegment _c = (MemorySegment) Win32Native.SetCapture.invokeExact(hWnd);
                    emit(new InputEvent.MouseDown(mouseX(lParam), mouseY(lParam), MouseButton.LEFT, 1, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_LBUTTONDBLCLK -> {
                    emit(new InputEvent.MouseDown(mouseX(lParam), mouseY(lParam), MouseButton.LEFT, 2, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_LBUTTONUP -> {
                    int _r = (int) Win32Native.ReleaseCapture.invokeExact();
                    emit(new InputEvent.MouseUp(mouseX(lParam), mouseY(lParam), MouseButton.LEFT, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_RBUTTONDOWN -> {
                    emit(new InputEvent.MouseDown(mouseX(lParam), mouseY(lParam), MouseButton.RIGHT, 1, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_RBUTTONUP -> {
                    emit(new InputEvent.MouseUp(mouseX(lParam), mouseY(lParam), MouseButton.RIGHT, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_MOUSEWHEEL -> {
                    short wheelDelta = (short) ((wParam >>> 16) & 0xFFFF);
                    float dy = -(wheelDelta / 120.0f) * 48.0f;
                    emit(new InputEvent.MouseWheel(mouseX(lParam), mouseY(lParam), 0f, dy, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_KEYDOWN -> {
                    KeyCode code = KeyCode.fromWin32Vk((int) (wParam & 0xFFFF));
                    boolean repeat = (lParam & (1L << 30)) != 0;
                    emit(new InputEvent.KeyDown(code, currentModifiers(), repeat));
                    return 0L;
                }
                case Win32Native.WM_KEYUP -> {
                    KeyCode code = KeyCode.fromWin32Vk((int) (wParam & 0xFFFF));
                    emit(new InputEvent.KeyUp(code, currentModifiers()));
                    return 0L;
                }
                case Win32Native.WM_CHAR -> {
                    char ch = (char) (wParam & 0xFFFF);
                    if (ch >= 0x20 && ch != 0x7F) {
                        emit(new InputEvent.CharInput(String.valueOf(ch)));
                    }
                    return 0L;
                }
                case Win32Native.WM_SETFOCUS -> {
                    emit(new InputEvent.WindowFocus(true));
                    return 0L;
                }
                case Win32Native.WM_KILLFOCUS -> {
                    emit(new InputEvent.WindowFocus(false));
                    return 0L;
                }
                case Win32Native.WM_GETOBJECT -> {
                    if (uiaBridge != null && lParam == Win32UiaBridge.UIA_ROOT_OBJECT_ID) {
                        long res = uiaBridge.handleWmGetObject(wParam, lParam);
                        if (res != 0L) return res;
                    }
                }
                case Win32Native.WM_CLOSE -> {
                    emit(new InputEvent.WindowClose());
                    int _d = (int) Win32Native.DestroyWindow.invokeExact(hWnd);
                    return 0L;
                }
                case Win32Native.WM_DESTROY -> {
                    Win32Native.PostQuitMessage.invokeExact(0);
                    return 0L;
                }
                default -> {}
            }
            return (long) Win32Native.DefWindowProcW.invokeExact(hWnd, msg, wParam, lParam);
        } catch (Throwable t) {
            t.printStackTrace();
            return 0L;
        }
    }

    private void emit(InputEvent event) {
        WindowListener l = this.listener;
        if (l != null) {
            l.onEvent(event);
        }
    }
}
