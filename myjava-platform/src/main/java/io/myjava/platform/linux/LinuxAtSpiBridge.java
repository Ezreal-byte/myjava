package io.myjava.platform.linux;

import io.myjava.a11y.A11yBridge;
import io.myjava.a11y.A11yTree;
import io.myjava.a11y.A11yTreeDiff;

/**
 * Linux AT-SPI2 accessibility bridge tracking {@link A11yTree} diffs for D-Bus screen readers.
 */
public final class LinuxAtSpiBridge implements A11yBridge {
    private volatile A11yTree latestTree = A11yTree.EMPTY;

    @Override
    public void updateTree(A11yTree tree, A11yTreeDiff diff) {
        this.latestTree = tree;
    }

    public A11yTree latestTree() {
        return latestTree;
    }
}
