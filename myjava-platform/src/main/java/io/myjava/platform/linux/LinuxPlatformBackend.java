package io.myjava.platform.linux;

import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowConfig;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java 25 FFM Linux native platform backend (XCB · Vulkan · Pango/Cairo · AT-SPI).
 */
public final class LinuxPlatformBackend implements PlatformBackend {
    private final boolean forceCpu;
    private final Arena arena = Arena.ofShared();
    private final PangoTextShaper shaper = new PangoTextShaper();
    private final List<XcbWindow> windows = new ArrayList<>();
    private XcbNative xcb;
    private MemorySegment conn = MemorySegment.NULL;

    private final Clipboard clipboard = new Clipboard() {
        private String data = "";
        @Override public String getText() { return data; }
        @Override public void setText(String text) { data = text == null ? "" : text; }
    };

    public LinuxPlatformBackend() {
        this(false);
    }

    public LinuxPlatformBackend(boolean forceCpu) {
        this.forceCpu = forceCpu;
    }

    private synchronized void ensureConnected() {
        if (xcb == null) {
            xcb = new XcbNative(arena);
            try {
                conn = (MemorySegment) xcb.xcb_connect.invokeExact(MemorySegment.NULL, MemorySegment.NULL);
                if (conn.address() == 0L) {
                    throw new IllegalStateException("xcb_connect failed (DISPLAY not available)");
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable t) {
                throw new RuntimeException("Failed to connect to X11/XCB display", t);
            }
        }
    }

    @Override
    public String name() {
        return forceCpu
                ? "Linux (XCB · Built-in CPU Rasterizer)"
                : "Linux (XCB · Vulkan · Pango/Cairo · AT-SPI)";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        ensureConnected();
        XcbWindow win = new XcbWindow(xcb, conn, config, forceCpu);
        windows.add(win);
        return win;
    }

    @Override public TextShaper textShaper() { return shaper; }
    @Override public Clipboard clipboard() { return clipboard; }

    /**
     * Demand-driven XCB event loop blocking in xcb_wait_for_event (Idle: zero frames).
     */
    @Override
    public void runEventLoop() {
        ensureConnected();
        try {
            while (!windows.isEmpty() && windows.stream().anyMatch(w -> !w.isClosed())) {
                for (XcbWindow w : windows) w.renderIfPending();
                MemorySegment ev = (MemorySegment) xcb.xcb_wait_for_event.invokeExact(conn);
                if (ev.address() == 0L) break;
                for (XcbWindow w : windows) {
                    if (!w.isClosed()) w.handleXcbEvent(ev);
                }
            }
        } catch (Throwable t) {
            throw new RuntimeException("XCB event loop failed", t);
        } finally {
            close();
        }
    }

    @Override
    public void wakeUp() {
        for (XcbWindow w : windows) w.requestFrame();
    }

    @Override
    public void close() {
        for (XcbWindow w : windows) w.close();
        windows.clear();
        if (xcb != null && conn.address() != 0L) {
            try { xcb.xcb_disconnect.invokeExact(conn); } catch (Throwable ignored) {}
            conn = MemorySegment.NULL;
        }
        shaper.close();
        arena.close();
    }
}
