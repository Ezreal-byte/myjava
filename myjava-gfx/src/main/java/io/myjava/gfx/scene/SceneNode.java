package io.myjava.gfx.scene;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.canvas.DisplayList;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A retained node in the scene graph storing geometry, clipping, opacity, and a cached {@link DisplayList}.
 */
public final class SceneNode {
    private final long id;
    private Rect bounds = Rect.EMPTY;
    private Rect previousBounds = Rect.EMPTY;
    private Rect clipRect = null;
    private CornerRadius clipRadius = CornerRadius.ZERO;
    private float offsetX = 0f;
    private float offsetY = 0f;
    private float opacity = 1f;
    private boolean visible = true;
    private boolean dirty = true;
    private DisplayList displayList = DisplayList.EMPTY;
    private final List<SceneNode> children = new ArrayList<>();

    public SceneNode(long id) {
        this.id = id;
    }

    public long id() { return id; }
    public Rect bounds() { return bounds; }
    public Rect previousBounds() { return previousBounds; }
    public Rect clipRect() { return clipRect; }
    public CornerRadius clipRadius() { return clipRadius; }
    public float offsetX() { return offsetX; }
    public float offsetY() { return offsetY; }
    public float opacity() { return opacity; }
    public boolean isVisible() { return visible; }
    public boolean isDirty() { return dirty; }
    public DisplayList displayList() { return displayList; }
    public List<SceneNode> children() { return Collections.unmodifiableList(children); }

    public void setBounds(Rect newBounds) {
        if (!this.bounds.equals(newBounds)) {
            this.previousBounds = this.bounds;
            this.bounds = newBounds;
            this.dirty = true;
        }
    }

    public void setClip(Rect clipRect, CornerRadius clipRadius) {
        this.clipRect = clipRect;
        this.clipRadius = clipRadius == null ? CornerRadius.ZERO : clipRadius;
        this.dirty = true;
    }

    public void setOffset(float dx, float dy) {
        if (this.offsetX != dx || this.offsetY != dy) {
            this.offsetX = dx;
            this.offsetY = dy;
            this.dirty = true;
        }
    }

    public void setOpacity(float opacity) {
        float clamped = Math.clamp(opacity, 0f, 1f);
        if (this.opacity != clamped) {
            this.opacity = clamped;
            this.dirty = true;
        }
    }

    public void setVisible(boolean visible) {
        if (this.visible != visible) {
            this.visible = visible;
            this.dirty = true;
        }
    }

    public void setDisplayList(DisplayList displayList) {
        this.displayList = displayList == null ? DisplayList.EMPTY : displayList;
        this.dirty = true;
    }

    public void setChildren(List<SceneNode> newChildren) {
        this.children.clear();
        this.children.addAll(newChildren);
        this.dirty = true;
    }

    public void addChild(SceneNode child) {
        this.children.add(child);
        this.dirty = true;
    }

    public void clearDirty() {
        this.dirty = false;
        this.previousBounds = this.bounds;
    }

    public void collectDamage(DamageTracker tracker) {
        if (dirty) {
            if (!previousBounds.isEmpty()) tracker.addDamage(previousBounds.expand(16f));
            if (!bounds.isEmpty()) tracker.addDamage(bounds.expand(16f));
        }
        for (SceneNode child : children) {
            child.collectDamage(tracker);
        }
    }

    public void paint(Canvas canvas, Rect cullRect) {
        if (!visible || opacity <= 0f) return;
        // Cull subtree when clipped to an area outside cullRect
        if (clipRect != null && cullRect != null && !clipRect.intersects(cullRect)) {
            return;
        }
        boolean hasState = clipRect != null || offsetX != 0f || offsetY != 0f || opacity < 1f;
        if (hasState) {
            canvas.save();
            if (clipRect != null) {
                if (clipRadius.isZero()) {
                    canvas.clipRect(clipRect);
                } else {
                    canvas.clipRoundedRect(clipRect, clipRadius);
                }
            }
            if (offsetX != 0f || offsetY != 0f) {
                canvas.translate(offsetX, offsetY);
            }
            if (opacity < 1f) {
                canvas.pushOpacity(opacity);
            }
        }

        if (!displayList.isEmpty()) {
            displayList.replay(canvas);
        }
        Rect childCull = (cullRect != null && (offsetX != 0f || offsetY != 0f))
                ? cullRect.translate(-offsetX, -offsetY)
                : cullRect;
        for (SceneNode child : children) {
            child.paint(canvas, childCull);
        }

        if (hasState) {
            if (opacity < 1f) {
                canvas.popOpacity();
            }
            canvas.restore();
        }
        clearDirty();
    }
}
