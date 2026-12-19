package io.myjava.platform.headless;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowConfig;

public final class HeadlessPlatformBackend implements PlatformBackend {
    private String clipboardText = "";
    private HeadlessWindow lastWindow;

    private final Clipboard clipboard = new Clipboard() {
        @Override public String getText() { return clipboardText; }
        @Override public void setText(String text) { clipboardText = text == null ? "" : text; }
    };

    @Override
    public String name() {
        return "Headless";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        lastWindow = new HeadlessWindow(config);
        return lastWindow;
    }

    public HeadlessWindow lastWindow() {
        return lastWindow;
    }

    @Override
    public TextShaper textShaper() {
        return FallbackTextShaper.INSTANCE;
    }

    @Override
    public Clipboard clipboard() {
        return clipboard;
    }

    @Override
    public void runEventLoop() {
        if (lastWindow != null) {
            lastWindow.pumpFrameIfDirty();
        }
    }

    @Override
    public void wakeUp() {
        // Driven synchronously by tests
    }
}
