package io.myjava.gfx.cpu;

import io.myjava.gfx.canvas.Canvas;

/**
 * Built-in pure-Java CPU rasterizer owning an offscreen {@link PixelBuffer}.
 */
public final class CpuRasterizer {
    private final PixelBuffer buffer;

    public CpuRasterizer(int widthPx, int heightPx) {
        this.buffer = new PixelBuffer(widthPx, heightPx);
    }

    public PixelBuffer buffer() {
        return buffer;
    }

    public void resize(int widthPx, int heightPx) {
        buffer.resize(widthPx, heightPx);
    }

    public Canvas beginFrame(float dpiScale) {
        return new CpuCanvas(buffer, dpiScale);
    }
}
