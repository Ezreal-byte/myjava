package io.myjava.ui.core;

import io.myjava.a11y.A11yTree;
import io.myjava.a11y.A11yTreeDiff;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.scene.FrameScheduler;
import io.myjava.gfx.scene.Scene;
import io.myjava.gfx.scene.SceneNode;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.platform.KeyCode;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowListener;
import io.myjava.ui.input.FocusManager;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.state.ReactiveContext;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Central UI runtime connecting declarative {@link UiNode}s, reactive {@link Signal}s,
 * Flexbox layout, retained {@link Scene} graph, {@link A11yTree} diffing, {@link FocusManager},
 * {@link Keymap}, and demand-driven {@link FrameScheduler} (Idle: zero frames).
 */
public final class UiHost implements WindowListener {
    private final PlatformBackend backend;
    private final NativeWindow window;
    private final UiNode root;
    private final Supplier<Theme> themeSupplier;
    private final FrameScheduler scheduler = new FrameScheduler();
    private final FocusManager focusManager = new FocusManager();
    private final Keymap keymap;
    private final Scene scene = new Scene();
    private final UiContext ctx;

    private final List<AutoCloseable> reactiveSubs = new ArrayList<>();
    private A11yTree currentA11yTree = A11yTree.EMPTY;
    private boolean treeDirty = true;

    public UiHost(
            PlatformBackend backend,
            NativeWindow window,
            UiNode root,
            Supplier<Theme> themeSupplier,
            Keymap keymap
    ) {
        this.backend = backend;
        this.window = window;
        this.root = root;
        this.themeSupplier = themeSupplier != null ? themeSupplier : Theme::light;
        this.keymap = keymap != null ? keymap : new Keymap();
        this.ctx = new UiContext(
                this.themeSupplier.get(),
                backend.textShaper(),
                backend.clipboard(),
                focusManager,
                this.keymap,
                scheduler,
                window,
                this
        );
        scheduler.setWakeCallback(() -> {
            treeDirty = true;
            window.requestFrame();
        });
        window.setListener(this);
    }

    public UiContext context() { return ctx; }
    public FrameScheduler scheduler() { return scheduler; }
    public FocusManager focusManager() { return focusManager; }
    public Keymap keymap() { return keymap; }
    public Scene scene() { return scene; }
    public A11yTree a11yTree() { return currentA11yTree; }
    public NativeWindow window() { return window; }
    public UiNode root() { return root; }

    public void markDirty() {
        treeDirty = true;
        scheduler.requestFrame();
    }

    private UiNode activeModalScope() {
        return findModalScope(root);
    }

    private UiNode findModalScope(UiNode node) {
        if (node == null || !node.isVisible()) return null;
        for (int i = node.children().size() - 1; i >= 0; i--) {
            UiNode found = findModalScope(node.children().get(i));
            if (found != null) return found;
        }
        return node.isModalScope() ? node : null;
    }

    @Override
    public void onEvent(InputEvent event) {
        boolean handled = false;

        switch (event) {
            case InputEvent.MouseMove m -> {
                UiNode target = ctx.activeNode() != null ? ctx.activeNode() : hitTestWithOverlays(m.x(), m.y());
                if (target != ctx.hoveredNode()) {
                    ctx.setHoveredNode(target);
                    CursorType cursor = target != null ? target.cursor() : CursorType.DEFAULT;
                    ctx.setCursor(cursor);
                    markDirty();
                }
                if (ctx.activeNode() != null) {
                    handled = ctx.activeNode().onEvent(event, ctx);
                } else if (target != null) {
                    handled = bubbleEvent(target, event);
                }
            }
            case InputEvent.MouseDown m -> {
                UiNode target = hitTestWithOverlays(m.x(), m.y());
                // Close popups when clicking outside an overlay
                if (!ctx.overlays().isEmpty() && !isInsideAnyOverlay(target)) {
                    for (UiContext.OverlayEntry oe : List.copyOf(ctx.overlays())) {
                        oe.owner().onEvent(new InputEvent.KeyDown(KeyCode.ESCAPE, m.modifiers(), false), ctx);
                    }
                    markDirty();
                }
                ctx.setActiveNode(target);
                UiNode focusable = findNearestFocusable(target);
                if (focusable != null) {
                    focusManager.focus(focusable, false);
                } else {
                    focusManager.clearFocus();
                }
                if (target != null) {
                    handled = bubbleEvent(target, event);
                }
                markDirty();
            }
            case InputEvent.MouseUp m -> {
                UiNode target = ctx.activeNode() != null ? ctx.activeNode() : hitTestWithOverlays(m.x(), m.y());
                ctx.setActiveNode(null);
                if (target != null) {
                    handled = bubbleEvent(target, event);
                }
                markDirty();
            }
            case InputEvent.MouseWheel w -> {
                UiNode target = hitTestWithOverlays(w.x(), w.y());
                if (target != null) {
                    handled = bubbleEvent(target, event);
                }
                if (handled) markDirty();
            }
            case InputEvent.KeyDown k -> {
                if (k.key() == KeyCode.TAB && !k.modifiers().ctrl() && !k.modifiers().alt()) {
                    UiNode scope = activeModalScope();
                    focusManager.moveFocus(scope != null ? scope : root, k.modifiers().shift());
                    handled = true;
                    markDirty();
                } else {
                    UiNode focused = focusManager.focused();
                    if (focused != null) {
                        handled = bubbleEvent(focused, event);
                    }
                    if (!handled && k.key() == KeyCode.ESCAPE) {
                        UiNode modal = activeModalScope();
                        if (modal != null) {
                            handled = modal.onEvent(event, ctx);
                        }
                    }
                    if (!handled) {
                        handled = keymap.dispatch(k.key(), k.modifiers());
                    }
                    if (handled) markDirty();
                }
            }
            case InputEvent.KeyUp _ -> {
                UiNode focused = focusManager.focused();
                if (focused != null) {
                    handled = bubbleEvent(focused, event);
                    if (handled) markDirty();
                }
            }
            case InputEvent.CharInput _ -> {
                UiNode focused = focusManager.focused();
                if (focused != null) {
                    handled = focused.onEvent(event, ctx);
                    if (handled) markDirty();
                }
            }
            case InputEvent.WindowResize _ -> {
                scene.invalidateFull(new Rect(0, 0, window.logicalSize().width(), window.logicalSize().height()));
                markDirty();
            }
            case InputEvent.WindowFocus _ -> markDirty();
            case InputEvent.WindowClose _ -> cleanupSubscriptions();
        }
    }

    private UiNode hitTestWithOverlays(float x, float y) {
        List<UiContext.OverlayEntry> ovs = ctx.overlays();
        for (int i = ovs.size() - 1; i >= 0; i--) {
            UiNode hit = ovs.get(i).popup().hitTest(x, y);
            if (hit != null) return hit;
        }
        UiNode modal = activeModalScope();
        if (modal != null) {
            UiNode hit = modal.hitTest(x, y);
            return hit != null ? hit : modal;
        }
        return root.hitTest(x, y);
    }

    private boolean isInsideAnyOverlay(UiNode node) {
        if (node == null) return false;
        for (UiContext.OverlayEntry oe : ctx.overlays()) {
            UiNode cur = node;
            while (cur != null) {
                if (cur == oe.popup() || cur == oe.owner()) return true;
                cur = cur.parent();
            }
        }
        return false;
    }

    private UiNode findNearestFocusable(UiNode node) {
        UiNode cur = node;
        while (cur != null) {
            if (cur.isFocusable() && !cur.isDisabled()) return cur;
            cur = cur.parent();
        }
        return null;
    }

    private boolean bubbleEvent(UiNode start, InputEvent event) {
        UiNode cur = start;
        while (cur != null) {
            if (cur.onEvent(event, ctx)) return true;
            cur = cur.parent();
        }
        return false;
    }

    @Override
    public void onRender(Canvas canvas, Size logicalSize, float dpiScale) {
        scheduler.consumeFrameRequest();
        Rect viewport = new Rect(0, 0, logicalSize.width(), logicalSize.height());

        cleanupSubscriptions();
        Set<Signal<?>> deps = ReactiveContext.trackReads(() -> {
            Theme currentTheme = themeSupplier.get();
            ctx.setTheme(currentTheme);
            scene.setClearColor(currentTheme.canvasBg());
            ctx.clearOverlays();

            // 1. Measure & Arrange Flexbox tree
            root.measure(io.myjava.ui.layout.LayoutConstraints.tight(viewport.width(), viewport.height()), ctx);
            root.arrange(viewport, ctx);

            // Validate focus still exists in active scope
            UiNode modal = activeModalScope();
            focusManager.validateFocus(modal != null ? modal : root);

            // 2. Sync Retained Scene Graph (root + overlays)
            SceneNode rootScene = root.syncScene(ctx);
            if (!ctx.overlays().isEmpty()) {
                SceneNode wrapper = new SceneNode(0L);
                wrapper.setBounds(viewport);
                List<SceneNode> layers = new ArrayList<>();
                layers.add(rootScene);
                for (UiContext.OverlayEntry oe : ctx.overlays()) {
                    layers.add(oe.popup().syncScene(ctx));
                }
                wrapper.setChildren(layers);
                scene.setRoot(wrapper, viewport);
            } else {
                scene.setRoot(rootScene, viewport);
            }

            // 3. Rebuild & Diff Accessibility Tree
            A11yTree nextA11y = new A11yTree(root.buildA11yTree(ctx), focusManager.focusedId());
            A11yTreeDiff diff = A11yTreeDiff.compute(currentA11yTree, nextA11y);
            currentA11yTree = nextA11y;
            if (!diff.isEmpty() && window.a11yBridge() != null) {
                window.a11yBridge().updateTree(currentA11yTree, diff);
            }
        });

        for (Signal<?> sig : deps) {
            reactiveSubs.add(sig.subscribe(_ -> markDirty()));
        }

        // 4. Render retained scene onto GPU or CPU Canvas
        scene.render(canvas, viewport);
        treeDirty = false;
        scheduler.recordFrameRendered();
    }

    private void cleanupSubscriptions() {
        for (AutoCloseable sub : reactiveSubs) {
            try { sub.close(); } catch (Exception ignored) {}
        }
        reactiveSubs.clear();
    }
}
