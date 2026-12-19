package io.myjava.platform.linux;

import io.myjava.a11y.A11yBridge;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.CursorType;
import io.myjava.platform.GraphicsSurface;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyModifiers;
import io.myjava.platform.MouseButton;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.WindowConfig;
import io.myjava.platform.WindowListener;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.concurrent.atomic.AtomicBoolean;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

/**
 * Pure Java 25 FFM Linux XCB Native Window backed by Vulkan/XCB surface and AT-SPI bridge.
 */
public final class XcbWindow implements NativeWindow {
    private final XcbNative xcb;
    private final MemorySegment conn;
    private final int windowId;
    private final int gcId;
    private final GraphicsSurface surface;
    private final LinuxAtSpiBridge a11yBridge = new LinuxAtSpiBridge();
    private final AtomicBoolean framePending = new AtomicBoolean(true);

    private volatile WindowListener listener;
    private float logicalWidth;
    private float logicalHeight;
    private boolean closed = false;

    public XcbWindow(XcbNative xcb, MemorySegment conn, WindowConfig config, boolean forceCpu) {
        this.xcb = xcb;
        this.conn = conn;
        this.logicalWidth = config.width();
        this.logicalHeight = config.height();

        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment setup = (MemorySegment) xcb.xcb_get_setup.invokeExact(conn);
            MemorySegment iter = (MemorySegment) xcb.xcb_setup_roots_iterator.invokeExact(setup);
            MemorySegment screen = iter.get(ADDRESS, 0).reinterpret(40);
            int rootWin = screen.get(JAVA_INT, 0);
            int whitePixel = screen.get(JAVA_INT, 8);
            int rootVisual = screen.get(JAVA_INT, 32);
            byte rootDepth = screen.get(JAVA_BYTE, 36);

            this.windowId = (int) xcb.xcb_generate_id.invokeExact(conn);
            this.gcId = (int) xcb.xcb_generate_id.invokeExact(conn);

            int mask = XcbNative.XCB_CW_BACK_PIXEL | XcbNative.XCB_CW_EVENT_MASK;
            int eventMask = XcbNative.XCB_EVENT_MASK_EXPOSURE
                    | XcbNative.XCB_EVENT_MASK_STRUCTURE_NOTIFY
                    | XcbNative.XCB_EVENT_MASK_POINTER_MOTION
                    | XcbNative.XCB_EVENT_MASK_BUTTON_PRESS
                    | XcbNative.XCB_EVENT_MASK_BUTTON_RELEASE
                    | XcbNative.XCB_EVENT_MASK_KEY_PRESS
                    | XcbNative.XCB_EVENT_MASK_KEY_RELEASE;
            MemorySegment vals = scratch.allocate(JAVA_INT, 2);
            vals.setAtIndex(JAVA_INT, 0, whitePixel);
            vals.setAtIndex(JAVA_INT, 1, eventMask);

            int _cw = (int) xcb.xcb_create_window.invokeExact(
                    conn, (byte) XcbNative.XCB_COPY_FROM_PARENT, windowId, rootWin,
                    (short) 0, (short) 0, (short) config.width(), (short) config.height(),
                    (short) 0, (short) XcbNative.XCB_WINDOW_CLASS_INPUT_OUTPUT,
                    rootVisual, mask, vals);

            int _gc = (int) xcb.xcb_create_gc.invokeExact(conn, gcId, windowId, 0, MemorySegment.NULL);
            setTitle(config.title());

            this.surface = new VulkanGpuSurface(xcb, conn, windowId, gcId, rootDepth,
                    config.width(), config.height(), forceCpu);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("Failed to create XcbWindow", t);
        }
    }

    @Override public void setListener(WindowListener listener) { this.listener = listener; }

    @Override
    public void show() {
        try {
            int _m = (int) xcb.xcb_map_window.invokeExact(conn, windowId);
            int _f = (int) xcb.xcb_flush.invokeExact(conn);
            renderIfPending();
        } catch (Throwable ignored) {}
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            try {
                int _d = (int) xcb.xcb_destroy_window.invokeExact(conn, windowId);
                int _f = (int) xcb.xcb_flush.invokeExact(conn);
            } catch (Throwable ignored) {}
            surface.close();
        }
    }

    @Override
    public void setTitle(String title) {
        try (Arena scratch = Arena.ofConfined()) {
            String t = title == null ? "" : title;
            MemorySegment bytes = scratch.allocateFrom(t);
            int _p = (int) xcb.xcb_change_property.invokeExact(
                    conn, (byte) XcbNative.XCB_PROP_MODE_REPLACE, windowId,
                    XcbNative.XCB_ATOM_WM_NAME, XcbNative.XCB_ATOM_STRING, (byte) 8, t.length(), bytes);
        } catch (Throwable ignored) {}
    }

    @Override public Size logicalSize() { return new Size(logicalWidth, logicalHeight); }
    @Override public float dpiScale() { return 1.0f; }
    @Override public void requestFrame() { framePending.set(true); }
    @Override public void setCursor(CursorType cursor) {}
    @Override public void setImePosition(float x, float y) {}
    @Override public String rendererName() { return surface.backendName(); }
    @Override public boolean isGpuAccelerated() { return surface.isGpuAccelerated(); }
    @Override public A11yBridge a11yBridge() { return a11yBridge; }
    public boolean isClosed() { return closed; }

    public void renderIfPending() {
        if (!closed && framePending.getAndSet(false) && listener != null) {
            Canvas c = surface.beginFrame(logicalWidth, logicalHeight, 1.0f);
            try {
                listener.onRender(c, logicalSize(), 1.0f);
            } finally {
                surface.endFrame();
            }
        }
    }

    public void handleXcbEvent(MemorySegment ev) {
        MemorySegment e = ev.reinterpret(32);
        int type = e.get(JAVA_BYTE, 0) & 0x7F;
        switch (type) {
            case XcbNative.XCB_EXPOSE -> {
                requestFrame();
                renderIfPending();
            }
            case XcbNative.XCB_CONFIGURE_NOTIFY -> {
                int w = e.get(JAVA_SHORT, 16) & 0xFFFF;
                int h = e.get(JAVA_SHORT, 18) & 0xFFFF;
                if (w > 0 && h > 0 && (w != logicalWidth || h != logicalHeight)) {
                    logicalWidth = w;
                    logicalHeight = h;
                    surface.resize(w, h);
                    emit(new InputEvent.WindowResize(w, h, 1.0f));
                    requestFrame();
                }
            }
            case XcbNative.XCB_MOTION_NOTIFY -> {
                float mx = e.get(JAVA_SHORT, 24);
                float my = e.get(JAVA_SHORT, 26);
                emit(new InputEvent.MouseMove(mx, my, KeyModifiers.NONE));
            }
            case XcbNative.XCB_BUTTON_PRESS -> {
                int detail = e.get(JAVA_BYTE, 1) & 0xFF;
                float mx = e.get(JAVA_SHORT, 24);
                float my = e.get(JAVA_SHORT, 26);
                if (detail == 4 || detail == 5) {
                    emit(new InputEvent.MouseWheel(mx, my, 0f, detail == 4 ? -48f : 48f, KeyModifiers.NONE));
                } else {
                    emit(new InputEvent.MouseDown(mx, my, detail == 3 ? MouseButton.RIGHT : MouseButton.LEFT, 1, KeyModifiers.NONE));
                }
            }
            case XcbNative.XCB_BUTTON_RELEASE -> {
                int detail = e.get(JAVA_BYTE, 1) & 0xFF;
                float mx = e.get(JAVA_SHORT, 24);
                float my = e.get(JAVA_SHORT, 26);
                if (detail != 4 && detail != 5) {
                    emit(new InputEvent.MouseUp(mx, my, detail == 3 ? MouseButton.RIGHT : MouseButton.LEFT, KeyModifiers.NONE));
                }
            }
            default -> {}
        }
        renderIfPending();
    }

    private void emit(InputEvent event) {
        WindowListener l = this.listener;
        if (l != null) l.onEvent(event);
    }
}
