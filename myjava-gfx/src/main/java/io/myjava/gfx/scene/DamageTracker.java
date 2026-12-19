package io.myjava.gfx.scene;

import io.myjava.gfx.geom.Rect;

/**
 * Tracks union of dirty screen regions for minimal repaint and subtree culling.
 */
public final class DamageTracker {
    private Rect dirtyRegion = Rect.EMPTY;
    private boolean fullDamage = false;

    public void addDamage(Rect rect) {
        if (fullDamage || rect == null || rect.isEmpty()) return;
        dirtyRegion = dirtyRegion.union(rect);
    }

    public void markFullDamage(Rect viewport) {
        this.fullDamage = true;
        this.dirtyRegion = viewport;
    }

    public boolean hasDamage() {
        return fullDamage || !dirtyRegion.isEmpty();
    }

    public boolean isFullDamage() {
        return fullDamage;
    }

    public Rect dirtyRegion(Rect viewport) {
        if (fullDamage) return viewport;
        return dirtyRegion.intersect(viewport);
    }

    public void reset() {
        dirtyRegion = Rect.EMPTY;
        fullDamage = false;
    }
}
