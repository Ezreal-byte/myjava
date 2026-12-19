package io.myjava.ui.input;

import io.myjava.ui.core.UiNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages keyboard focus traversal (Tab / Shift+Tab), focus-visible rings, and modal focus trapping.
 */
public final class FocusManager {
    private UiNode focused;
    private boolean keyboardFocusVisible = false;

    public UiNode focused() {
        return focused;
    }

    public long focusedId() {
        return focused != null ? focused.id() : -1L;
    }

    public boolean isFocused(UiNode node) {
        return focused == node;
    }

    public boolean isKeyboardFocusVisible() {
        return keyboardFocusVisible;
    }

    public void focus(UiNode node, boolean viaKeyboard) {
        if (node != null && (!node.isFocusable() || node.isDisabled())) {
            return;
        }
        if (this.focused == node && this.keyboardFocusVisible == viaKeyboard) {
            return;
        }
        UiNode prev = this.focused;
        this.focused = node;
        this.keyboardFocusVisible = viaKeyboard;
        if (prev != null) prev.onFocusChanged(false);
        if (node != null) node.onFocusChanged(true);
    }

    public void clearFocus() {
        focus(null, false);
    }

    public void moveFocus(UiNode scopeRoot, boolean backwards) {
        if (scopeRoot == null) return;
        List<UiNode> list = new ArrayList<>();
        collectFocusables(scopeRoot, list);
        if (list.isEmpty()) return;

        int idx = list.indexOf(focused);
        int nextIdx;
        if (idx < 0) {
            nextIdx = backwards ? list.size() - 1 : 0;
        } else {
            nextIdx = backwards
                    ? (idx - 1 + list.size()) % list.size()
                    : (idx + 1) % list.size();
        }
        focus(list.get(nextIdx), true);
    }

    public void validateFocus(UiNode scopeRoot) {
        if (focused == null) return;
        List<UiNode> list = new ArrayList<>();
        if (scopeRoot != null) {
            collectFocusables(scopeRoot, list);
        }
        if (!list.contains(focused)) {
            clearFocus();
        }
    }

    private void collectFocusables(UiNode node, List<UiNode> out) {
        if (!node.isVisible() || node.isDisabled()) return;
        if (node.isFocusable()) {
            out.add(node);
        }
        for (UiNode child : node.children()) {
            collectFocusables(child, out);
        }
    }
}
