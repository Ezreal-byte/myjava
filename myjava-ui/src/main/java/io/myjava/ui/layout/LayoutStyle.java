package io.myjava.ui.layout;

import io.myjava.gfx.geom.Insets;

/**
 * Mutable Flexbox layout style attached to every {@code UiNode}.
 */
public final class LayoutStyle {
    public Length width = Length.AUTO;
    public Length height = Length.AUTO;
    public float minWidth = 0f;
    public float maxWidth = Float.POSITIVE_INFINITY;
    public float minHeight = 0f;
    public float maxHeight = Float.POSITIVE_INFINITY;
    public float flexGrow = 0f;
    public float flexShrink = 1f;
    public FlexDirection direction = FlexDirection.COLUMN;
    public JustifyContent justifyContent = JustifyContent.START;
    public AlignItems alignItems = AlignItems.STRETCH;
    public float gap = 0f;
    public Insets padding = Insets.ZERO;
    public Insets margin = Insets.ZERO;

    public float resolveWidth(float parentWidth, float intrinsicWidth) {
        float raw = switch (width) {
            case Length.Px px -> px.value();
            case Length.Percent p -> Float.isFinite(parentWidth) ? parentWidth * (p.percent() / 100f) : intrinsicWidth;
            case Length.Fill _ -> Float.isFinite(parentWidth) ? parentWidth : intrinsicWidth;
            case Length.Auto _ -> intrinsicWidth;
        };
        return Math.clamp(raw, minWidth, Math.max(minWidth, maxWidth));
    }

    public float resolveHeight(float parentHeight, float intrinsicHeight) {
        float raw = switch (height) {
            case Length.Px px -> px.value();
            case Length.Percent p -> Float.isFinite(parentHeight) ? parentHeight * (p.percent() / 100f) : intrinsicHeight;
            case Length.Fill _ -> Float.isFinite(parentHeight) ? parentHeight : intrinsicHeight;
            case Length.Auto _ -> intrinsicHeight;
        };
        return Math.clamp(raw, minHeight, Math.max(minHeight, maxHeight));
    }
}
