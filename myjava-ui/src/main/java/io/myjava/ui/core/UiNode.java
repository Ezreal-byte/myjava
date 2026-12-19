package io.myjava.ui.core;

import io.myjava.a11y.A11yAction;
import io.myjava.a11y.A11yNode;
import io.myjava.a11y.A11yRole;
import io.myjava.a11y.A11yState;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.canvas.RecordingCanvas;
import io.myjava.gfx.geom.Insets;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.scene.SceneNode;
import io.myjava.platform.CursorType;
import io.myjava.platform.InputEvent;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.LayoutStyle;
import io.myjava.ui.layout.Length;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Base class for every declarative UI component and layout container in MyJava.
 * Owns a retained {@link SceneNode} and contributes to the {@link io.myjava.a11y.A11yTree}.
 */
public abstract class UiNode {
    private static final AtomicLong ID_SEQ = new AtomicLong(1);

    private final long id = ID_SEQ.getAndIncrement();
    private final SceneNode sceneNode = new SceneNode(id);
    protected final LayoutStyle layout = new LayoutStyle();
    protected final List<UiNode> children = new ArrayList<>();

    private String testId = "";
    private boolean visible = true;
    private boolean disabled = false;
    private float opacity = 1f;
    private Rect bounds = Rect.EMPTY;
    private UiNode parent;

    public long id() { return id; }
    public SceneNode sceneNode() { return sceneNode; }
    public LayoutStyle layoutStyle() { return layout; }
    public Rect bounds() { return bounds; }
    public UiNode parent() { return parent; }
    public String testId() { return testId; }
    public boolean isVisible() { return visible; }
    public boolean isDisabled() { return disabled; }
    public float opacity() { return opacity; }
    public boolean isFocusable() { return false; }
    public boolean isModalScope() { return false; }
    public CursorType cursor() { return CursorType.DEFAULT; }

    public List<UiNode> children() {
        return Collections.unmodifiableList(children);
    }

    protected void addChildInternal(UiNode child) {
        if (child != null) {
            child.parent = this;
            children.add(child);
        }
    }

    protected void clearChildrenInternal() {
        for (UiNode c : children) {
            c.parent = null;
        }
        children.clear();
    }

    // Fluent layout & common modifiers (covariant return via generic helper or direct self methods)
    public UiNode id(String testId) { this.testId = testId == null ? "" : testId; return this; }
    public UiNode visible(boolean v) { this.visible = v; return this; }
    public UiNode disabled(boolean d) { this.disabled = d; return this; }
    public UiNode opacity(float op) { this.opacity = Math.clamp(op, 0f, 1f); return this; }
    public UiNode width(float px) { layout.width = Length.px(px); return this; }
    public UiNode width(Length len) { layout.width = len; return this; }
    public UiNode widthFill() { layout.width = Length.FILL; return this; }
    public UiNode height(float px) { layout.height = Length.px(px); return this; }
    public UiNode height(Length len) { layout.height = len; return this; }
    public UiNode heightFill() { layout.height = Length.FILL; return this; }
    public UiNode minWidth(float px) { layout.minWidth = px; return this; }
    public UiNode maxWidth(float px) { layout.maxWidth = px; return this; }
    public UiNode minHeight(float px) { layout.minHeight = px; return this; }
    public UiNode maxHeight(float px) { layout.maxHeight = px; return this; }
    public UiNode flexGrow(float grow) { layout.flexGrow = Math.max(0f, grow); return this; }
    public UiNode flexShrink(float shrink) { layout.flexShrink = Math.max(0f, shrink); return this; }
    public UiNode padding(float all) { layout.padding = Insets.all(all); return this; }
    public UiNode padding(float vertical, float horizontal) { layout.padding = Insets.symmetric(vertical, horizontal); return this; }
    public UiNode padding(float top, float right, float bottom, float left) { layout.padding = Insets.of(top, right, bottom, left); return this; }
    public UiNode margin(float all) { layout.margin = Insets.all(all); return this; }
    public UiNode gap(float gap) { layout.gap = Math.max(0f, gap); return this; }
    public UiNode direction(FlexDirection dir) { layout.direction = dir; return this; }
    public UiNode justify(JustifyContent jc) { layout.justifyContent = jc; return this; }
    public UiNode align(AlignItems ai) { layout.alignItems = ai; return this; }

    public abstract Size measure(LayoutConstraints constraints, UiContext ctx);

    public void arrange(Rect bounds, UiContext ctx) {
        this.bounds = bounds;
    }

    public abstract void paint(Canvas canvas, UiContext ctx);

    public boolean onEvent(InputEvent event, UiContext ctx) {
        return false;
    }

    public void onFocusChanged(boolean focused) {
        // Override in interactive nodes
    }

    /**
     * Hit-tests a point in root logical coordinates, returning the deepest visible target node.
     */
    public UiNode hitTest(float x, float y) {
        if (!isVisible() || !bounds.contains(x, y)) {
            return null;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            UiNode hit = children.get(i).hitTest(x, y);
            if (hit != null) return hit;
        }
        return this;
    }

    /**
     * Synchronizes this node and its subtree into the retained {@link SceneNode} tree.
     */
    public SceneNode syncScene(UiContext ctx) {
        boolean vis = isVisible();
        sceneNode.setVisible(vis);
        sceneNode.setOpacity(opacity);
        sceneNode.setBounds(bounds);
        if (!vis) {
            sceneNode.setDisplayList(null);
            sceneNode.setChildren(List.of());
            return sceneNode;
        }
        RecordingCanvas rec = new RecordingCanvas();
        paint(rec, ctx);
        sceneNode.setDisplayList(rec.finish());

        configureSceneClipAndOffset(sceneNode);

        List<SceneNode> childSceneNodes = new ArrayList<>(children.size());
        for (UiNode child : children) {
            if (child.isVisible()) {
                childSceneNodes.add(child.syncScene(ctx));
            }
        }
        sceneNode.setChildren(childSceneNodes);
        return sceneNode;
    }

    protected void configureSceneClipAndOffset(SceneNode node) {
        node.setClip(null, null);
        node.setOffset(0f, 0f);
    }

    public A11yRole a11yRole() { return A11yRole.GROUP; }
    public String a11yName() { return ""; }
    public String a11yValue() { return ""; }
    public Set<A11yAction> a11yActions() { return Set.of(); }

    public A11yState a11yState(UiContext ctx) {
        return A11yState.DEFAULT
                .withFocusable(isFocusable())
                .withFocused(ctx.focusManager().isFocused(this))
                .withDisabled(disabled)
                .withModal(isModalScope());
    }

    public A11yNode buildA11yTree(UiContext ctx) {
        List<A11yNode> childNodes = new ArrayList<>();
        for (UiNode c : children) {
            if (c.isVisible()) {
                childNodes.add(c.buildA11yTree(ctx));
            }
        }
        return new A11yNode(
                id,
                testId,
                a11yRole(),
                a11yName(),
                a11yValue(),
                bounds,
                a11yState(ctx),
                a11yActions(),
                childNodes
        );
    }
}
