package io.myjava.platform;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;

public interface WindowListener {
    void onEvent(InputEvent event);
    void onRender(Canvas canvas, Size logicalSize, float dpiScale);
}
