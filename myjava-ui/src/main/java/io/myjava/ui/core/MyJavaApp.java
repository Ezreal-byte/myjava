package io.myjava.ui.core;

import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.PlatformRegistry;
import io.myjava.platform.WindowConfig;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.theme.Theme;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fluent entry point for launching a MyJava native desktop application.
 */
public final class MyJavaApp {
    private String title;
    private int width;
    private int height;
    private int minWidth = 640;
    private int minHeight = 420;
    private boolean customTitleBar = false;
    private Supplier<Theme> themeSupplier = Theme::light;
    private final Keymap keymap = new Keymap();
    private Function<UiHost, UiNode> rootFactory;

    private MyJavaApp(String title, int width, int height) {
        this.title = title;
        this.width = width;
        this.height = height;
    }

    public static MyJavaApp create(String title, int width, int height) {
        return new MyJavaApp(title, width, height);
    }

    public MyJavaApp minSize(int minW, int minH) {
        this.minWidth = minW;
        this.minHeight = minH;
        return this;
    }

    public MyJavaApp customTitleBar(boolean enabled) {
        this.customTitleBar = enabled;
        return this;
    }

    public MyJavaApp theme(Supplier<Theme> themeSupplier) {
        this.themeSupplier = themeSupplier;
        return this;
    }

    public MyJavaApp shortcut(String keyStroke, String description, Runnable action) {
        keymap.bind(keyStroke, description, action);
        return this;
    }

    public MyJavaApp root(UiNode rootNode) {
        this.rootFactory = _ -> rootNode;
        return this;
    }

    public MyJavaApp root(Function<UiHost, UiNode> factory) {
        this.rootFactory = factory;
        return this;
    }

    public UiHost mount(PlatformBackend backend) {
        WindowConfig cfg = new WindowConfig(title, width, height, minWidth, minHeight, true, customTitleBar);
        NativeWindow window = backend.createWindow(cfg);
        // Temporary placeholder to pass host reference if needed
        final UiNode[] holder = new UiNode[1];
        UiNode wrapper = new UiNode() {
            @Override
            public io.myjava.gfx.geom.Size measure(io.myjava.ui.layout.LayoutConstraints c, UiContext ctx) {
                if (holder[0] == null) {
                    holder[0] = rootFactory.apply(ctx.host());
                    addChildInternal(holder[0]);
                }
                return holder[0].measure(c, ctx);
            }

            @Override
            public void arrange(io.myjava.gfx.geom.Rect b, UiContext ctx) {
                super.arrange(b, ctx);
                if (holder[0] != null) holder[0].arrange(b, ctx);
            }

            @Override
            public void paint(io.myjava.gfx.canvas.Canvas canvas, UiContext ctx) {
                // Delegate to child
            }
        };
        UiHost host = new UiHost(backend, window, wrapper, themeSupplier, keymap);
        window.show();
        return host;
    }

    public void run() {
        try (PlatformBackend backend = PlatformRegistry.createDefault()) {
            mount(backend);
            backend.runEventLoop();
        }
    }
}
