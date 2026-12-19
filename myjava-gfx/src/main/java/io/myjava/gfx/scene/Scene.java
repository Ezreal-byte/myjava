package io.myjava.gfx.scene;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.Color;

/**
 * Retained scene graph root with damage tracking and demand-driven painting.
 */
public final class Scene {
    private SceneNode root;
    private Color clearColor = Color.WHITE;
    private final DamageTracker damageTracker = new DamageTracker();
    private Rect lastDamageRect = Rect.EMPTY;
    private long lastPaintNanos = 0L;

    public SceneNode root() {
        return root;
    }

    public void setRoot(SceneNode root, Rect viewport) {
        this.root = root;
        damageTracker.markFullDamage(viewport);
    }

    public Color clearColor() {
        return clearColor;
    }

    public void setClearColor(Color color) {
        if (!this.clearColor.equals(color)) {
            this.clearColor = color;
            damageTracker.markFullDamage(new Rect(0, 0, 100_000, 100_000));
        }
    }

    public void invalidateFull(Rect viewport) {
        damageTracker.markFullDamage(viewport);
    }

    public Rect lastDamageRect() {
        return lastDamageRect;
    }

    public double lastPaintMillis() {
        return lastPaintNanos / 1_000_000.0;
    }

    public boolean render(Canvas canvas, Rect viewport) {
        long start = System.nanoTime();
        if (root != null) {
            root.collectDamage(damageTracker);
        }
        if (!damageTracker.hasDamage()) {
            return false;
        }
        Rect damage = damageTracker.dirtyRegion(viewport);
        lastDamageRect = damage;

        canvas.clear(clearColor);
        if (root != null) {
            root.paint(canvas, viewport);
        }
        damageTracker.reset();
        lastPaintNanos = System.nanoTime() - start;
        return true;
    }
}
