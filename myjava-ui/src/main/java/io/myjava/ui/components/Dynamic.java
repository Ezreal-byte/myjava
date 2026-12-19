package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Reactive structural container that swaps its child subtree when a key signal changes,
 * while preserving stateful child instances when the key stays identical.
 */
public final class Dynamic<K> extends UiNode {
    private final Supplier<K> keySupplier;
    private final java.util.function.Function<K, UiNode> builder;
    private K currentKey;
    private boolean initialized = false;
    private UiNode currentChild;

    public Dynamic(Supplier<K> keySupplier, java.util.function.Function<K, UiNode> builder) {
        this.keySupplier = keySupplier;
        this.builder = builder;
    }

    private void ensureSynced() {
        K nextKey = keySupplier.get();
        if (!initialized || !Objects.equals(currentKey, nextKey)) {
            initialized = true;
            currentKey = nextKey;
            clearChildrenInternal();
            currentChild = builder.apply(nextKey);
            if (currentChild != null) {
                addChildInternal(currentChild);
            }
        }
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        ensureSynced();
        if (currentChild == null || !currentChild.isVisible()) return Size.ZERO;
        return currentChild.measure(constraints, ctx);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        ensureSynced();
        if (currentChild != null && currentChild.isVisible()) {
            currentChild.arrange(bounds, ctx);
        }
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        // Child paints itself
    }
}
