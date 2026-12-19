package io.myjava.a11y;

import io.myjava.gfx.geom.Rect;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class A11yTreeTest {

    @Test
    void computesIncrementalTreeDiffs() {
        A11yNode btn1 = new A11yNode(2, "save", A11yRole.BUTTON, "Save", "", Rect.of(0, 0, 80, 36),
                A11yState.DEFAULT.withFocusable(true), Set.of(A11yAction.CLICK), List.of());
        A11yNode root1 = new A11yNode(1, "root", A11yRole.WINDOW, "App", "", Rect.of(0, 0, 800, 600),
                A11yState.DEFAULT, Set.of(), List.of(btn1));
        A11yTree t1 = new A11yTree(root1, -1);

        A11yNode btn2 = new A11yNode(2, "save", A11yRole.BUTTON, "Saved!", "", Rect.of(0, 0, 80, 36),
                A11yState.DEFAULT.withFocusable(true).withFocused(true), Set.of(A11yAction.CLICK), List.of());
        A11yNode badge = new A11yNode(3, "ok", A11yRole.BADGE, "Done", "", Rect.of(90, 0, 50, 24),
                A11yState.DEFAULT, Set.of(), List.of());
        A11yNode root2 = new A11yNode(1, "root", A11yRole.WINDOW, "App", "", Rect.of(0, 0, 800, 600),
                A11yState.DEFAULT, Set.of(), List.of(btn2, badge));
        A11yTree t2 = new A11yTree(root2, 2);

        A11yTreeDiff diff = A11yTreeDiff.compute(t1, t2);
        assertFalse(diff.isEmpty());
        assertEquals(1, diff.added().size());
        assertEquals(3L, diff.added().getFirst().id());
        assertEquals(1, diff.updated().size());
        assertEquals(2L, diff.updated().getFirst().id());
        assertTrue(diff.focusChanged());
        assertEquals(2L, diff.newFocusId());
    }
}
