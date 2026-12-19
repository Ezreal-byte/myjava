package io.myjava.platform;

import io.myjava.a11y.A11yBridge;
import io.myjava.gfx.geom.Size;

public interface NativeWindow extends AutoCloseable {
    void setListener(WindowListener listener);
    void show();
    void close();
    void setTitle(String title);
    Size logicalSize();
    float dpiScale();
    void requestFrame();
    void setCursor(CursorType cursor);
    void setImePosition(float logicalX, float logicalY);
    default void minimize() {}
    default void toggleMaximize() {}
    default boolean isMaximized() { return false; }
    default void startDragMove() {}
    String rendererName();
    boolean isGpuAccelerated();
    A11yBridge a11yBridge();
}
