package io.myjava.platform.win32;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.platform.GraphicsSurface;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

/**
 * No-GPU fallback surface that renders using the built-in pure-Java {@link CpuRasterizer}
 * and presents directly to a Win32 HWND via GDI StretchDIBits.
 */
public final class GdiCpuSurface implements GraphicsSurface {
    private final MemorySegment hwnd;
    private final CpuRasterizer rasterizer;
    private final Arena arena = Arena.ofConfined();
    private final MemorySegment bmiHeader;
    private MemorySegment nativePixelBuf;
    private int pixelCapacity;

    public GdiCpuSurface(MemorySegment hwnd, int widthPx, int heightPx) {
        this.hwnd = hwnd;
        this.rasterizer = new CpuRasterizer(Math.max(1, widthPx), Math.max(1, heightPx));
        this.bmiHeader = arena.allocate(40, 4);
        ensureNativeCapacity(Math.max(1, widthPx) * Math.max(1, heightPx));
    }

    private void ensureNativeCapacity(int pixels) {
        if (nativePixelBuf == null || pixels > pixelCapacity) {
            pixelCapacity = Math.max(pixels, 1024);
            nativePixelBuf = arena.allocate(JAVA_INT, pixelCapacity);
        }
    }

    @Override
    public String backendName() {
        return "Win32 · Built-in CPU Rasterizer (No-GPU Fallback)";
    }

    @Override
    public boolean isGpuAccelerated() {
        return false;
    }

    @Override
    public Canvas beginFrame(float logicalWidth, float logicalHeight, float dpiScale) {
        return rasterizer.beginFrame(dpiScale);
    }

    @Override
    public void endFrame() {
        PixelBuffer buf = rasterizer.buffer();
        int w = buf.width();
        int h = buf.height();
        int count = w * h;
        ensureNativeCapacity(count);
        MemorySegment.copy(buf.pixels(), 0, nativePixelBuf, ValueLayout.JAVA_INT, 0, count);

        // BITMAPINFOHEADER (top-down 32bpp BGRA)
        bmiHeader.fill((byte) 0);
        bmiHeader.set(JAVA_INT, 0, 40);
        bmiHeader.set(JAVA_INT, 4, w);
        bmiHeader.set(JAVA_INT, 8, -h);
        bmiHeader.set(JAVA_SHORT, 12, (short) 1);
        bmiHeader.set(JAVA_SHORT, 14, (short) 32);
        bmiHeader.set(JAVA_INT, 16, 0); // BI_RGB

        try {
            MemorySegment hdc = (MemorySegment) Win32Native.GetDC.invokeExact(hwnd);
            if (!ComSupport.isNull(hdc)) {
                try {
                    int _r = (int) Win32Native.StretchDIBits.invokeExact(
                            hdc, 0, 0, w, h,
                            0, 0, w, h,
                            nativePixelBuf, bmiHeader,
                            Win32Native.DIB_RGB_COLORS, Win32Native.SRCCOPY);
                } finally {
                    int _d = (int) Win32Native.ReleaseDC.invokeExact(hwnd, hdc);
                }
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void resize(int pixelWidth, int pixelHeight) {
        if (pixelWidth > 0 && pixelHeight > 0) {
            rasterizer.resize(pixelWidth, pixelHeight);
        }
    }

    @Override
    public void close() {
        arena.close();
    }
}
