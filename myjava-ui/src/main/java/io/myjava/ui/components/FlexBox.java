package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Insets;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.scene.SceneNode;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.AlignItems;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.layout.JustifyContent;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.layout.Length;
import io.myjava.ui.theme.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Full-featured Flexbox layout container powering {@code Box}, {@code Row}, {@code Column}, and {@code Card}.
 */
public class FlexBox extends UiNode {
    private Function<Theme, Color> backgroundFn;
    private Function<Theme, LinearGradient> gradientFn;
    private Function<Theme, Color> borderColorFn;
    private float borderWidth = 0f;
    private CornerRadius cornerRadius = CornerRadius.ZERO;
    private Function<Theme, BoxShadow> shadowFn;
    private boolean clipContent = false;
    private boolean cardStyle = false;
    private A11yRole role = A11yRole.GROUP;
    private String ariaName = "";

    public FlexBox(FlexDirection direction) {
        layout.direction = direction;
    }

    public FlexBox children(UiNode... nodes) {
        for (UiNode n : nodes) {
            addChildInternal(n);
        }
        return this;
    }

    public FlexBox children(List<? extends UiNode> nodes) {
        for (UiNode n : nodes) {
            addChildInternal(n);
        }
        return this;
    }

    public FlexBox child(UiNode node) {
        addChildInternal(node);
        return this;
    }

    public FlexBox background(Color color) {
        this.backgroundFn = _ -> color;
        return this;
    }

    public FlexBox background(Function<Theme, Color> fn) {
        this.backgroundFn = fn;
        return this;
    }

    public FlexBox gradient(LinearGradient gradient) {
        this.gradientFn = _ -> gradient;
        return this;
    }

    public FlexBox gradient(Function<Theme, LinearGradient> fn) {
        this.gradientFn = fn;
        return this;
    }

    public FlexBox border(Color color, float width) {
        this.borderColorFn = _ -> color;
        this.borderWidth = width;
        return this;
    }

    public FlexBox border(Function<Theme, Color> fn, float width) {
        this.borderColorFn = fn;
        this.borderWidth = width;
        return this;
    }

    public FlexBox radius(float r) {
        this.cornerRadius = CornerRadius.all(r);
        return this;
    }

    public FlexBox radius(CornerRadius cr) {
        this.cornerRadius = cr;
        return this;
    }

    public FlexBox shadow(BoxShadow shadow) {
        this.shadowFn = _ -> shadow;
        return this;
    }

    public FlexBox shadow(Function<Theme, BoxShadow> fn) {
        this.shadowFn = fn;
        return this;
    }

    public FlexBox card() {
        this.cardStyle = true;
        this.cornerRadius = CornerRadius.all(12f);
        this.layout.padding = Insets.all(20f);
        this.borderWidth = 1f;
        this.backgroundFn = Theme::surface;
        this.borderColorFn = Theme::border;
        this.shadowFn = Theme::shadowSm;
        return this;
    }

    public FlexBox clip(boolean clip) {
        this.clipContent = clip;
        return this;
    }

    public FlexBox aria(A11yRole role, String name) {
        this.role = role;
        this.ariaName = name == null ? "" : name;
        return this;
    }

    // Covariant fluent overrides for ergonomic chaining
    @Override public FlexBox id(String testId) { super.id(testId); return this; }
    @Override public FlexBox width(float px) { super.width(px); return this; }
    @Override public FlexBox width(Length len) { super.width(len); return this; }
    @Override public FlexBox widthFill() { super.widthFill(); return this; }
    @Override public FlexBox height(float px) { super.height(px); return this; }
    @Override public FlexBox height(Length len) { super.height(len); return this; }
    @Override public FlexBox heightFill() { super.heightFill(); return this; }
    @Override public FlexBox minWidth(float px) { super.minWidth(px); return this; }
    @Override public FlexBox maxWidth(float px) { super.maxWidth(px); return this; }
    @Override public FlexBox minHeight(float px) { super.minHeight(px); return this; }
    @Override public FlexBox maxHeight(float px) { super.maxHeight(px); return this; }
    @Override public FlexBox flexGrow(float grow) { super.flexGrow(grow); return this; }
    @Override public FlexBox padding(float all) { super.padding(all); return this; }
    @Override public FlexBox padding(float v, float h) { super.padding(v, h); return this; }
    @Override public FlexBox padding(float t, float r, float b, float l) { super.padding(t, r, b, l); return this; }
    @Override public FlexBox margin(float all) { super.margin(all); return this; }
    @Override public FlexBox gap(float gap) { super.gap(gap); return this; }
    @Override public FlexBox justify(JustifyContent jc) { super.justify(jc); return this; }
    @Override public FlexBox align(AlignItems ai) { super.align(ai); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        if (!isVisible()) return Size.ZERO;
        Insets pad = layout.padding;
        float availW = constraints.maxWidth();
        float availH = constraints.maxHeight();

        // Constrain inner measurement by explicit width/height if specified
        float fixedW = switch (layout.width) {
            case Length.Px px -> Math.min(px.value(), availW);
            case Length.Percent p -> Float.isFinite(availW) ? availW * (p.percent() / 100f) : availW;
            default -> Math.min(availW, layout.maxWidth);
        };
        float fixedH = switch (layout.height) {
            case Length.Px px -> Math.min(px.value(), availH);
            case Length.Percent p -> Float.isFinite(availH) ? availH * (p.percent() / 100f) : availH;
            default -> Math.min(availH, layout.maxHeight);
        };

        float innerMaxW = Float.isFinite(fixedW) ? Math.max(0f, fixedW - pad.horizontal()) : Float.POSITIVE_INFINITY;
        float innerMaxH = Float.isFinite(fixedH) ? Math.max(0f, fixedH - pad.vertical()) : Float.POSITIVE_INFINITY;

        boolean isRow = layout.direction == FlexDirection.ROW;
        List<UiNode> vis = visibleChildren();
        float totalMain = 0f;
        float maxCross = 0f;

        if (!vis.isEmpty()) {
            float gapTotal = layout.gap * (vis.size() - 1);
            // Two-pass measure for flexGrow children when main axis is finite
            float fixedMainUsed = gapTotal;
            float totalGrow = 0f;
            List<Size> measured = new ArrayList<>(vis.size());
            for (int i = 0; i < vis.size(); i++) measured.add(Size.ZERO);

            for (int i = 0; i < vis.size(); i++) {
                UiNode child = vis.get(i);
                float g = child.layoutStyle().flexGrow;
                if (g > 0f && ((isRow && Float.isFinite(innerMaxW)) || (!isRow && Float.isFinite(innerMaxH)))) {
                    totalGrow += g;
                } else {
                    Insets cm = child.layoutStyle().margin;
                    float cwMax = isRow
                            ? (Float.isFinite(innerMaxW) ? Math.max(0f, innerMaxW - fixedMainUsed - cm.horizontal()) : Float.POSITIVE_INFINITY)
                            : (Float.isFinite(innerMaxW) ? Math.max(0f, innerMaxW - cm.horizontal()) : Float.POSITIVE_INFINITY);
                    float chMax = isRow
                            ? (Float.isFinite(innerMaxH) ? Math.max(0f, innerMaxH - cm.vertical()) : Float.POSITIVE_INFINITY)
                            : (Float.isFinite(innerMaxH) ? Math.max(0f, innerMaxH - fixedMainUsed - cm.vertical()) : Float.POSITIVE_INFINITY);
                    Size sz = child.measure(LayoutConstraints.loose(cwMax, chMax), ctx);
                    measured.set(i, sz);
                    float main = isRow ? sz.width() + cm.horizontal() : sz.height() + cm.vertical();
                    float cross = isRow ? sz.height() + cm.vertical() : sz.width() + cm.horizontal();
                    fixedMainUsed += main;
                    maxCross = Math.max(maxCross, cross);
                }
            }

            if (totalGrow > 0f) {
                float mainLimit = isRow ? innerMaxW : innerMaxH;
                float rem = Math.max(0f, mainLimit - fixedMainUsed);
                for (int i = 0; i < vis.size(); i++) {
                    UiNode child = vis.get(i);
                    float g = child.layoutStyle().flexGrow;
                    if (g > 0f) {
                        Insets cm = child.layoutStyle().margin;
                        float share = rem * (g / totalGrow);
                        LayoutConstraints cc = isRow
                                ? new LayoutConstraints(Math.max(0f, share - cm.horizontal()), Math.max(0f, share - cm.horizontal()),
                                0f, Math.max(0f, innerMaxH - cm.vertical()))
                                : new LayoutConstraints(0f, Math.max(0f, innerMaxW - cm.horizontal()),
                                Math.max(0f, share - cm.vertical()), Math.max(0f, share - cm.vertical()));
                        Size sz = child.measure(cc, ctx);
                        measured.set(i, sz);
                        float cross = isRow ? sz.height() + cm.vertical() : sz.width() + cm.horizontal();
                        maxCross = Math.max(maxCross, cross);
                    }
                }
                totalMain = Math.max(fixedMainUsed, mainLimit);
            } else {
                totalMain = fixedMainUsed;
            }
        }

        float intrinsicW = (isRow ? totalMain : maxCross) + pad.horizontal();
        float intrinsicH = (isRow ? maxCross : totalMain) + pad.vertical();
        float finalW = constraints.clampWidth(layout.resolveWidth(availW, intrinsicW));
        float finalH = constraints.clampHeight(layout.resolveHeight(availH, intrinsicH));
        return new Size(finalW, finalH);
    }

    @Override
    public void arrange(Rect bounds, UiContext ctx) {
        super.arrange(bounds, ctx);
        if (!isVisible()) return;
        Rect content = bounds.inset(layout.padding);
        List<UiNode> vis = visibleChildren();
        if (vis.isEmpty()) return;

        boolean isRow = layout.direction == FlexDirection.ROW;
        float mainAvail = isRow ? content.width() : content.height();
        float crossAvail = isRow ? content.height() : content.width();
        float gapTotal = layout.gap * (vis.size() - 1);

        Size[] childSizes = new Size[vis.size()];
        float fixedMain = gapTotal;
        float totalGrow = 0f;

        for (int i = 0; i < vis.size(); i++) {
            UiNode c = vis.get(i);
            float g = c.layoutStyle().flexGrow;
            Insets m = c.layoutStyle().margin;
            if (g > 0f) {
                totalGrow += g;
                fixedMain += isRow ? m.horizontal() : m.vertical();
            } else {
                float cwMax = isRow ? Math.max(0f, mainAvail - m.horizontal()) : Math.max(0f, crossAvail - m.horizontal());
                float chMax = isRow ? Math.max(0f, crossAvail - m.vertical()) : Math.max(0f, mainAvail - m.vertical());
                Size sz = c.measure(LayoutConstraints.loose(cwMax, chMax), ctx);
                childSizes[i] = sz;
                fixedMain += (isRow ? sz.width() + m.horizontal() : sz.height() + m.vertical());
            }
        }

        float freeMain = Math.max(0f, mainAvail - fixedMain);
        if (totalGrow > 0f) {
            for (int i = 0; i < vis.size(); i++) {
                UiNode c = vis.get(i);
                float g = c.layoutStyle().flexGrow;
                if (g > 0f) {
                    Insets m = c.layoutStyle().margin;
                    float share = freeMain * (g / totalGrow);
                    float w = isRow ? share : Math.max(0f, crossAvail - m.horizontal());
                    float h = isRow ? Math.max(0f, crossAvail - m.vertical()) : share;
                    Size sz = c.measure(isRow
                            ? new LayoutConstraints(w, w, 0f, h)
                            : new LayoutConstraints(0f, w, h, h), ctx);
                    childSizes[i] = isRow
                            ? new Size(share, sz.height())
                            : new Size(sz.width(), share);
                }
            }
            freeMain = 0f;
        }

        float startOffset = 0f;
        float extraGap = layout.gap;
        switch (layout.justifyContent) {
            case START -> {}
            case CENTER -> startOffset = freeMain * 0.5f;
            case END -> startOffset = freeMain;
            case SPACE_BETWEEN -> {
                if (vis.size() > 1) extraGap = layout.gap + freeMain / (vis.size() - 1);
            }
            case SPACE_AROUND -> {
                float slot = freeMain / vis.size();
                startOffset = slot * 0.5f;
                extraGap = layout.gap + slot;
            }
        }

        float cursor = (isRow ? content.x() : content.y()) + startOffset;
        for (int i = 0; i < vis.size(); i++) {
            UiNode c = vis.get(i);
            Insets m = c.layoutStyle().margin;
            Size sz = childSizes[i];
            float cMain = isRow ? sz.width() : sz.height();
            float cCross = isRow ? sz.height() : sz.width();

            boolean fillCross = layout.alignItems == AlignItems.STRETCH
                    && ((isRow && (c.layoutStyle().height instanceof Length.Fill))
                    || (!isRow && (c.layoutStyle().width instanceof Length.Fill || c.layoutStyle().width instanceof Length.Auto)));

            float finalCross = fillCross
                    ? Math.max(0f, crossAvail - (isRow ? m.vertical() : m.horizontal()))
                    : Math.min(cCross, Math.max(0f, crossAvail - (isRow ? m.vertical() : m.horizontal())));

            float crossStart = switch (layout.alignItems) {
                case START, STRETCH -> isRow ? content.y() + m.top() : content.x() + m.left();
                case CENTER -> (isRow ? content.y() : content.x()) + (crossAvail - finalCross) * 0.5f;
                case END -> (isRow ? content.bottom() - m.bottom() : content.right() - m.right()) - finalCross;
            };

            Rect childRect = isRow
                    ? new Rect(cursor + m.left(), crossStart, cMain, finalCross)
                    : new Rect(crossStart, cursor + m.top(), finalCross, cMain);
            c.arrange(childRect, ctx);
            cursor += cMain + (isRow ? m.horizontal() : m.vertical()) + extraGap;
        }
    }

    @Override
    protected void configureSceneClipAndOffset(SceneNode node) {
        if (clipContent) {
            node.setClip(bounds(), cornerRadius);
        } else {
            node.setClip(null, null);
        }
        node.setOffset(0f, 0f);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Theme t = ctx.theme();
        Rect b = bounds();
        if (shadowFn != null) {
            BoxShadow sh = shadowFn.apply(t);
            if (sh != null && sh.isVisible()) {
                canvas.drawShadow(b, cornerRadius, sh);
            }
        }
        if (gradientFn != null) {
            LinearGradient g = gradientFn.apply(t);
            if (g != null) {
                canvas.fillRoundedRectGradient(b, cornerRadius, g);
            }
        } else if (backgroundFn != null) {
            Color bg = backgroundFn.apply(t);
            if (bg != null && !bg.isTransparent()) {
                canvas.fillRoundedRect(b, cornerRadius, bg);
            }
        }
        if (borderWidth > 0f && borderColorFn != null) {
            Color bc = borderColorFn.apply(t);
            if (bc != null && !bc.isTransparent()) {
                canvas.strokeRoundedRect(b, cornerRadius, new Stroke(bc, borderWidth));
            }
        }
    }

    @Override public A11yRole a11yRole() { return role; }
    @Override public String a11yName() { return ariaName; }

    private List<UiNode> visibleChildren() {
        List<UiNode> list = new ArrayList<>(children.size());
        for (UiNode c : children) {
            if (c.isVisible()) list.add(c);
        }
        return list;
    }
}
