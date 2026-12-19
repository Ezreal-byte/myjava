package io.myjava.test;

import io.myjava.a11y.A11yNode;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yTree;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.gfx.geom.Rect;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.KeyModifiers;
import io.myjava.platform.MouseButton;
import io.myjava.platform.WindowConfig;
import io.myjava.platform.headless.HeadlessPlatformBackend;
import io.myjava.platform.headless.HeadlessWindow;
import io.myjava.ui.core.MyJavaApp;
import io.myjava.ui.core.UiHost;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.input.KeyStroke;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.theme.Theme;
import org.junit.jupiter.api.Assertions;

import java.util.List;
import java.util.function.Supplier;

/**
 * Viva-style no-window headless test harness for JUnit 5 tests.
 * Runs the full UI pipeline (Layout, Retained Scene, A11y Tree, CPU Rasterizer) without creating any OS window.
 */
public final class UiTestHarness implements AutoCloseable {
    private final HeadlessPlatformBackend backend;
    private final HeadlessWindow window;
    private final UiHost host;

    private UiTestHarness(HeadlessPlatformBackend backend, HeadlessWindow window, UiHost host) {
        this.backend = backend;
        this.window = window;
        this.host = host;
        flush();
    }

    public static UiTestHarness mount(UiNode root, int width, int height) {
        return mount(root, width, height, Theme::light, new Keymap());
    }

    public static UiTestHarness mount(UiNode root, int width, int height, Supplier<Theme> theme, Keymap keymap) {
        HeadlessPlatformBackend backend = new HeadlessPlatformBackend();
        HeadlessWindow window = (HeadlessWindow) backend.createWindow(WindowConfig.of("Headless Test", width, height));
        UiHost host = new UiHost(backend, window, root, theme, keymap);
        window.show();
        return new UiTestHarness(backend, window, host);
    }

    public static UiTestHarness mount(MyJavaApp app) {
        HeadlessPlatformBackend backend = new HeadlessPlatformBackend();
        UiHost host = app.mount(backend);
        return new UiTestHarness(backend, backend.lastWindow(), host);
    }

    public UiHost host() { return host; }
    public HeadlessWindow window() { return window; }
    public HeadlessPlatformBackend backend() { return backend; }
    public A11yTree a11yTree() { return host.a11yTree(); }
    public PixelBuffer pixelBuffer() { return window.pixelBuffer(); }
    public long frameCount() { return window.renderedFrames(); }

    /**
     * Pumps at most one frame if dirty; returns true if a frame was rendered.
     */
    public boolean pump() {
        return window.pumpFrameIfDirty();
    }

    public void flush() {
        int guard = 0;
        while (window.pumpFrameIfDirty() && guard++ < 16) {
            // Drain pending demand-driven frames
        }
    }

    public void assertIdleZeroFrames() {
        long before = frameCount();
        boolean rendered = pump();
        Assertions.assertFalse(rendered, "Expected zero frames while idle, but a frame was rendered");
        Assertions.assertEquals(before, frameCount(), "Frame count changed while idle");
    }

    public void assertFrameCount(long expected) {
        Assertions.assertEquals(expected, frameCount(), "Unexpected rendered frame count");
    }

    public ElementRef findByTestId(String testId) {
        A11yNode node = a11yTree().findFirst(n -> testId.equals(n.testId()))
                .orElseThrow(() -> new AssertionError("No element found with testId='" + testId + "'\nTree:\n"
                        + String.join("\n", a11yTree().formatOutline())));
        return new ElementRef(this, node);
    }

    public ElementRef findByRole(A11yRole role, String nameContains) {
        A11yNode node = a11yTree().findFirst(n -> n.role() == role && n.name().contains(nameContains))
                .orElseThrow(() -> new AssertionError("No element found with role=" + role + " name~='" + nameContains + "'\nTree:\n"
                        + String.join("\n", a11yTree().formatOutline())));
        return new ElementRef(this, node);
    }

    public ElementRef findByText(String textContains) {
        A11yNode node = a11yTree().findFirst(n -> n.name().contains(textContains) || n.value().contains(textContains))
                .orElseThrow(() -> new AssertionError("No element found matching text '" + textContains + "'\nTree:\n"
                        + String.join("\n", a11yTree().formatOutline())));
        return new ElementRef(this, node);
    }

    public List<A11yNode> allByRole(A11yRole role) {
        return a11yTree().findAll(n -> n.role() == role);
    }

    public void assertTextPresent(String text) {
        findByText(text);
    }

    public void assertTextAbsent(String text) {
        var found = a11yTree().findFirst(n -> n.name().contains(text) || n.value().contains(text));
        Assertions.assertTrue(found.isEmpty(), "Expected text '" + text + "' to be absent, but found: " + found);
    }

    public void clickAt(float x, float y) {
        window.dispatchEvent(new InputEvent.MouseMove(x, y, KeyModifiers.NONE));
        window.dispatchEvent(new InputEvent.MouseDown(x, y, MouseButton.LEFT, 1, KeyModifiers.NONE));
        window.dispatchEvent(new InputEvent.MouseUp(x, y, MouseButton.LEFT, KeyModifiers.NONE));
        flush();
    }

    public void doubleClickAt(float x, float y) {
        window.dispatchEvent(new InputEvent.MouseDown(x, y, MouseButton.LEFT, 2, KeyModifiers.NONE));
        window.dispatchEvent(new InputEvent.MouseUp(x, y, MouseButton.LEFT, KeyModifiers.NONE));
        flush();
    }

    public void drag(float x1, float y1, float x2, float y2) {
        window.dispatchEvent(new InputEvent.MouseDown(x1, y1, MouseButton.LEFT, 1, KeyModifiers.NONE));
        window.dispatchEvent(new InputEvent.MouseMove(x2, y2, KeyModifiers.NONE));
        window.dispatchEvent(new InputEvent.MouseUp(x2, y2, MouseButton.LEFT, KeyModifiers.NONE));
        flush();
    }

    public void wheel(float x, float y, float deltaY) {
        window.dispatchEvent(new InputEvent.MouseWheel(x, y, 0f, deltaY, KeyModifiers.NONE));
        flush();
    }

    public void typeText(String text) {
        for (int i = 0; i < text.length(); i++) {
            window.dispatchEvent(new InputEvent.CharInput(String.valueOf(text.charAt(i))));
        }
        flush();
    }

    public void pressKey(KeyCode key) {
        pressKey(key, KeyModifiers.NONE);
    }

    public void pressKey(KeyCode key, KeyModifiers mods) {
        window.dispatchEvent(new InputEvent.KeyDown(key, mods, false));
        window.dispatchEvent(new InputEvent.KeyUp(key, mods));
        flush();
    }

    public void shortcut(String spec) {
        KeyStroke ks = KeyStroke.parse(spec);
        pressKey(ks.key(), new KeyModifiers(ks.ctrl(), ks.shift(), ks.alt(), false));
    }

    public void resize(float width, float height) {
        window.dispatchEvent(new InputEvent.WindowResize(width, height, 1.0f));
        flush();
    }

    @Override
    public void close() {
        window.close();
        backend.close();
    }

    public static final class ElementRef {
        private final UiTestHarness harness;
        private final A11yNode node;

        ElementRef(UiTestHarness harness, A11yNode node) {
            this.harness = harness;
            this.node = node;
        }

        public A11yNode node() { return node; }
        public Rect bounds() { return node.bounds(); }

        public ElementRef click() {
            Rect b = node.bounds();
            harness.clickAt(b.centerX(), b.centerY());
            return this;
        }

        public ElementRef doubleClick() {
            Rect b = node.bounds();
            harness.doubleClickAt(b.centerX(), b.centerY());
            return this;
        }
    }
}
