package io.myjava.ui.core;

import io.myjava.gfx.canvas.RecordingCanvas;
import io.myjava.gfx.scene.FrameScheduler;
import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.CursorType;
import io.myjava.platform.NativeWindow;
import io.myjava.ui.input.FocusManager;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.theme.Theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared runtime context passed to UI nodes during measure, arrange, paint, and input dispatch.
 */
public final class UiContext {
    private Theme theme;
    private final TextShaper textShaper;
    private final Clipboard clipboard;
    private final FocusManager focusManager;
    private final Keymap keymap;
    private final FrameScheduler scheduler;
    private final NativeWindow window;
    private final UiHost host;

    private UiNode hoveredNode;
    private UiNode activeNode;
    private final RecordingCanvas sharedRecorder = new RecordingCanvas();
    private final List<OverlayEntry> overlays = new ArrayList<>();

    public record OverlayEntry(UiNode owner, UiNode popup) {}

    public UiContext(
            Theme theme,
            TextShaper textShaper,
            Clipboard clipboard,
            FocusManager focusManager,
            Keymap keymap,
            FrameScheduler scheduler,
            NativeWindow window,
            UiHost host
    ) {
        this.theme = theme;
        this.textShaper = textShaper;
        this.clipboard = clipboard;
        this.focusManager = focusManager;
        this.keymap = keymap;
        this.scheduler = scheduler;
        this.window = window;
        this.host = host;
    }

    public Theme theme() { return theme; }
    public void setTheme(Theme theme) { this.theme = theme; }
    public TextShaper textShaper() { return textShaper; }
    public Clipboard clipboard() { return clipboard; }
    public FocusManager focusManager() { return focusManager; }
    public Keymap keymap() { return keymap; }
    public FrameScheduler scheduler() { return scheduler; }
    public NativeWindow window() { return window; }
    public UiHost host() { return host; }

    public UiNode hoveredNode() { return hoveredNode; }
    public void setHoveredNode(UiNode node) { this.hoveredNode = node; }
    public boolean isHovered(UiNode node) { return hoveredNode == node; }

    public UiNode activeNode() { return activeNode; }
    public void setActiveNode(UiNode node) { this.activeNode = node; }
    public boolean isActive(UiNode node) { return activeNode == node; }

    public void requestFrame() {
        scheduler.requestFrame();
    }

    public void setCursor(CursorType cursor) {
        if (window != null) {
            window.setCursor(cursor);
        }
    }

    public void setImePosition(float x, float y) {
        if (window != null) {
            window.setImePosition(x, y);
        }
    }

    public RecordingCanvas recorder() {
        sharedRecorder.reset();
        return sharedRecorder;
    }

    public void clearOverlays() {
        overlays.clear();
    }

    public void addOverlay(UiNode owner, UiNode popup) {
        overlays.add(new OverlayEntry(owner, popup));
    }

    public List<OverlayEntry> overlays() {
        return overlays;
    }
}
