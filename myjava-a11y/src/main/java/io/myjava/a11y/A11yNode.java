package io.myjava.a11y;

import io.myjava.gfx.geom.Rect;

import java.util.List;
import java.util.Set;

/**
 * Immutable snapshot node in the framework accessibility tree.
 */
public record A11yNode(
        long id,
        String testId,
        A11yRole role,
        String name,
        String value,
        Rect bounds,
        A11yState state,
        Set<A11yAction> actions,
        List<A11yNode> children
) {
    public A11yNode {
        testId = testId == null ? "" : testId;
        name = name == null ? "" : name;
        value = value == null ? "" : value;
        bounds = bounds == null ? Rect.EMPTY : bounds;
        state = state == null ? A11yState.DEFAULT : state;
        actions = actions == null ? Set.of() : Set.copyOf(actions);
        children = children == null ? List.of() : List.copyOf(children);
    }
}
