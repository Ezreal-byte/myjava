package io.myjava.platform;

import io.myjava.gfx.canvas.Canvas;

public interface GraphicsSurface extends AutoCloseable {
    String backendName();
    boolean isGpuAccelerated();
    Canvas beginFrame(float logicalWidth, float logicalHeight, float dpiScale);
    void endFrame();
    void resize(int pixelWidth, int pixelHeight);

    @Override
    void close();
}
