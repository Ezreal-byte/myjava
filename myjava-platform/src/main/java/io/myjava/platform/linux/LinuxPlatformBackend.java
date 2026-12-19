package io.myjava.platform.linux;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowConfig;

/**
 * SPI placeholder for Linux native backend (XCB · Vulkan · Pango/Cairo · AT-SPI via Java 25 FFM).
 */
public final class LinuxPlatformBackend implements PlatformBackend {
    @Override
    public String name() {
        return "Linux (XCB · Vulkan · Pango — SPI Stub)";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        throw new UnsupportedOperationException(
                "Linux XCB/Vulkan FFM backend is reserved via PlatformBackend SPI. Run on Windows or use -Dmyjava.backend=headless.");
    }

    @Override
    public TextShaper textShaper() {
        return FallbackTextShaper.INSTANCE;
    }

    @Override
    public Clipboard clipboard() {
        return new Clipboard() {
            private String data = "";
            @Override public String getText() { return data; }
            @Override public void setText(String text) { data = text == null ? "" : text; }
        };
    }

    @Override public void runEventLoop() {}
    @Override public void wakeUp() {}
}
