package io.myjava.platform.macos;

import io.myjava.a11y.A11yBridge;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.CursorType;
import io.myjava.platform.GraphicsSurface;
import io.myjava.platform.InputEvent;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.WindowConfig;
import io.myjava.platform.WindowListener;

import java.lang.foreign.MemorySegment;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * macOS Cocoa NSWindow backed by Metal GPU surface via pure Java 25 FFM.
 */
public final class CocoaWindow implements NativeWindow {
    private static final long NS_STYLE_TITLED = 1L;
    private static final long NS_STYLE_CLOSABLE = 2L;
    private static final long NS_STYLE_MINIATURIZABLE = 4L;
    private static final long NS_STYLE_RESIZABLE = 8L;
    private static final long NS_STYLE_FULLSIZE_CONTENT = 1L << 15;

    private final ObjCRuntime objc;
    private final MemorySegment nsWindow;
    private final MemorySegment contentView;
    private final GraphicsSurface surface;
    private final MacOsA11yBridge a11yBridge;
    private final AtomicBoolean framePending = new AtomicBoolean(true);

    private volatile WindowListener listener;
    private float logicalWidth;
    private float logicalHeight;
    private float dpiScale = 2.0f;
    private boolean closed = false;

    public CocoaWindow(ObjCRuntime objc, WindowConfig config) {
        this.objc = objc;
        this.logicalWidth = config.width();
        this.logicalHeight = config.height();

        long mask = NS_STYLE_TITLED | NS_STYLE_CLOSABLE | NS_STYLE_MINIATURIZABLE;
        if (config.resizable()) mask |= NS_STYLE_RESIZABLE;
        if (config.customTitleBar()) mask |= NS_STYLE_FULLSIZE_CONTENT;

        MemorySegment allocated = objc.msgPtr(objc.cls("NSWindow"), "alloc");
        this.nsWindow = objc.initNSWindow(allocated, 100.0, 100.0, config.width(), config.height(), mask);
        objc.msgVoid(nsWindow, "setTitle:", objc.nsString(config.title()));
        if (config.customTitleBar()) {
            objc.msgVoidBool(nsWindow, "setTitlebarAppearsTransparent:", true);
        }
        objc.msgVoid(nsWindow, "center");

        double scale = objc.msgDouble(nsWindow, "backingScaleFactor");
        this.dpiScale = scale > 0 ? (float) scale : 1.0f;
        this.contentView = objc.msgPtr(nsWindow, "contentView");
        this.surface = new MetalGpuSurface(objc, contentView,
                Math.round(logicalWidth * dpiScale), Math.round(logicalHeight * dpiScale));
        this.a11yBridge = new MacOsA11yBridge(objc, nsWindow);
    }

    public MemorySegment nsWindow() { return nsWindow; }

    @Override public void setListener(WindowListener listener) { this.listener = listener; }

    @Override
    public void show() {
        objc.msgVoid(nsWindow, "makeKeyAndOrderFront:", MemorySegment.NULL);
        renderIfPending();
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            objc.msgVoid(nsWindow, "close");
            a11yBridge.close();
            surface.close();
        }
    }

    @Override
    public void setTitle(String title) {
        objc.msgVoid(nsWindow, "setTitle:", objc.nsString(title));
    }

    @Override public Size logicalSize() { return new Size(logicalWidth, logicalHeight); }
    @Override public float dpiScale() { return dpiScale; }
    @Override public void requestFrame() { framePending.set(true); }
    @Override public void setCursor(CursorType cursor) {}
    @Override public void setImePosition(float x, float y) {}
    @Override public void minimize() { objc.msgVoid(nsWindow, "miniaturize:", MemorySegment.NULL); }
    @Override public void toggleMaximize() { objc.msgVoid(nsWindow, "zoom:", MemorySegment.NULL); }
    @Override public String rendererName() { return surface.backendName(); }
    @Override public boolean isGpuAccelerated() { return surface.isGpuAccelerated(); }
    @Override public A11yBridge a11yBridge() { return a11yBridge; }

    public void renderIfPending() {
        if (!closed && framePending.getAndSet(false) && listener != null) {
            Canvas c = surface.beginFrame(logicalWidth, logicalHeight, dpiScale);
            try {
                listener.onRender(c, logicalSize(), dpiScale);
            } finally {
                surface.endFrame();
            }
        }
    }

    public void dispatch(InputEvent event) {
        if (listener != null) listener.onEvent(event);
    }
}
