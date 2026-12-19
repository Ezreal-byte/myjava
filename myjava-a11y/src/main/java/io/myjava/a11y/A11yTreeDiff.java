package io.myjava.a11y;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Incremental diff between two {@link A11yTree} snapshots, driving OS screen-reader notifications.
 */
public record A11yTreeDiff(
        List<A11yNode> added,
        List<Long> removed,
        List<A11yNode> updated,
        boolean focusChanged,
        long newFocusId
) {
    public boolean isEmpty() {
        return added.isEmpty() && removed.isEmpty() && updated.isEmpty() && !focusChanged;
    }

    public static A11yTreeDiff compute(A11yTree previous, A11yTree current) {
        Map<Long, A11yNode> prevMap = previous == null ? Map.of() : previous.nodeMap();
        Map<Long, A11yNode> currMap = current == null ? Map.of() : current.nodeMap();

        List<A11yNode> added = new ArrayList<>();
        List<Long> removed = new ArrayList<>();
        List<A11yNode> updated = new ArrayList<>();

        for (Map.Entry<Long, A11yNode> entry : currMap.entrySet()) {
            A11yNode prev = prevMap.get(entry.getKey());
            A11yNode curr = entry.getValue();
            if (prev == null) {
                added.add(curr);
            } else if (!nodePropsEqual(prev, curr)) {
                updated.add(curr);
            }
        }
        for (Long id : prevMap.keySet()) {
            if (!currMap.containsKey(id)) {
                removed.add(id);
            }
        }

        long prevFocus = previous == null ? -1L : previous.focusedNodeId();
        long currFocus = current == null ? -1L : current.focusedNodeId();
        return new A11yTreeDiff(
                List.copyOf(added),
                List.copyOf(removed),
                List.copyOf(updated),
                prevFocus != currFocus,
                currFocus
        );
    }

    private static boolean nodePropsEqual(A11yNode a, A11yNode b) {
        return a.role() == b.role()
                && Objects.equals(a.name(), b.name())
                && Objects.equals(a.value(), b.value())
                && Objects.equals(a.bounds(), b.bounds())
                && Objects.equals(a.state(), b.state());
    }
}
