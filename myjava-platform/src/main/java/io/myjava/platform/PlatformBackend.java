package io.myjava.platform;

import io.myjava.gfx.text.TextShaper;

public interface PlatformBackend extends AutoCloseable {
    String name();
    NativeWindow createWindow(WindowConfig config);
    TextShaper textShaper();
    Clipboard clipboard();
    void runEventLoop();
    void wakeUp();

    @Override
    default void close() {}
}
