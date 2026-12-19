package io.myjava.platform.headless;

import io.myjava.a11y.A11yBridge;
import io.myjava.a11y.A11yTree;
import io.myjava.a11y.A11yTreeDiff;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.gfx.geom.Size;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.WindowConfig;
import io.myjava.platform.WindowListener;

/**
 * Zero-window headless implementation backed by {@link CpuRasterizer} for automated testing and CI.
 */
public final class HeadlessWindow implements NativeWindow {
    private String title;
    private float logicalWidth;
    private float logicalHeight;
    private float dpiScale = 1.0f;
    private WindowListener listener;
    private CursorType cursor = CursorType.DEFAULT;
    private boolean frameRequested = true;
    private boolean open = true;
    private boolean maximized = false;
    private boolean minimized = false;
    private long renderedFrames = 0;
    private final CpuRasterizer rasterizer;
    private A11yTree lastA11yTree = A11yTree.EMPTY;

    private final A11yBridge a11yBridge = new A11yBridge() {
        @Override
        public void updateTree(A11yTree tree, A11yTreeDiff diff) {
            lastA11yTree = tree;
        }
    };

    public HeadlessWindow(WindowConfig config) {
        this.title = config.title();
        this.logicalWidth = config.width();
        this.logicalHeight = config.height();
        this.rasterizer = new CpuRasterizer(config.width(), config.height());
    }

    @Override
    public void setListener(WindowListener listener) {
        this.listener = listener;
    }

    @Override
    public void show() {
        open = true;
        requestFrame();
    }

    @Override
    public void close() {
        if (open) {
            open = false;
            if (listener != null) {
                listener.onEvent(new InputEvent.WindowClose());
            }
        }
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    public String title() {
        return title;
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
        frameRequested = true;
    }

    @Override
    public void setCursor(CursorType cursor) {
        this.cursor = cursor;
    }

    public CursorType cursor() {
        return cursor;
    }

    @Override
    public void setImePosition(float logicalX, float logicalY) {
        // No-op in headless mode
    }

    @Override
    public void minimize() {
        minimized = true;
    }

    @Override
    public void toggleMaximize() {
        maximized = !maximized;
        requestFrame();
    }

    @Override
    public boolean isMaximized() {
        return maximized;
    }

    public boolean isMinimized() {
        return minimized;
    }

    @Override
    public String rendererName() {
        return "Headless · CPU Rasterizer";
    }

    @Override
    public boolean isGpuAccelerated() {
        return false;
    }

    @Override
    public A11yBridge a11yBridge() {
        return a11yBridge;
    }

    public A11yTree lastA11yTree() {
        return lastA11yTree;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isFrameRequested() {
        return frameRequested;
    }

    public long renderedFrames() {
        return renderedFrames;
    }

    public PixelBuffer pixelBuffer() {
        return rasterizer.buffer();
    }

    public void dispatchEvent(InputEvent event) {
        if (event instanceof InputEvent.WindowResize r) {
            this.logicalWidth = r.logicalWidth();
            this.logicalHeight = r.logicalHeight();
            this.dpiScale = r.dpiScale();
            this.rasterizer.resize(
                    Math.max(1, Math.round(logicalWidth * dpiScale)),
                    Math.max(1, Math.round(logicalHeight * dpiScale))
            );
            this.frameRequested = true;
        }
        if (listener != null) {
            listener.onEvent(event);
        }
    }

    /**
     * Renders exactly one frame if and only if a frame was requested (Idle: zero frames).
     */
    public boolean pumpFrameIfDirty() {
        if (!frameRequested || listener == null) {
            return false;
        }
        frameRequested = false;
        Canvas canvas = rasterizer.beginFrame(dpiScale);
        listener.onRender(canvas, logicalSize(), dpiScale);
        renderedFrames++;
        return true;
    }
}
