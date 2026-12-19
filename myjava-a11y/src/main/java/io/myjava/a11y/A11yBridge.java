package io.myjava.a11y;

/**
 * OS-specific accessibility bridge SPI (Windows UI Automation, macOS NSAccessibility, Linux AT-SPI).
 */
public interface A11yBridge extends AutoCloseable {
    A11yBridge NOOP = new A11yBridge() {
        @Override public void updateTree(A11yTree tree, A11yTreeDiff diff) {}
        @Override public void close() {}
    };

    void updateTree(A11yTree tree, A11yTreeDiff diff);

    @Override
    default void close() {}
}
