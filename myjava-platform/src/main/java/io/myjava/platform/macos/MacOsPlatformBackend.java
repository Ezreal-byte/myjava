package io.myjava.platform.macos;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowConfig;

/**
 * SPI placeholder for macOS native backend (Cocoa · Metal · CoreText · NSAccessibility via Java 25 FFM).
 */
public final class MacOsPlatformBackend implements PlatformBackend {
    @Override
    public String name() {
        return "macOS (Cocoa · Metal · CoreText — SPI Stub)";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        throw new UnsupportedOperationException(
                "macOS Cocoa/Metal FFM backend is reserved via PlatformBackend SPI. Run on Windows or use -Dmyjava.backend=headless.");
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
