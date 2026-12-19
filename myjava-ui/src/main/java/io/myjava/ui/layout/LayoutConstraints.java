package io.myjava.ui.layout;

public record LayoutConstraints(float minWidth, float maxWidth, float minHeight, float maxHeight) {
    public static LayoutConstraints loose(float maxWidth, float maxHeight) {
        return new LayoutConstraints(0f, Math.max(0f, maxWidth), 0f, Math.max(0f, maxHeight));
    }

    public static LayoutConstraints tight(float width, float height) {
        float w = Math.max(0f, width);
        float h = Math.max(0f, height);
        return new LayoutConstraints(w, w, h, h);
    }

    public float clampWidth(float w) {
        return Math.clamp(w, minWidth, Math.max(minWidth, maxWidth));
    }

    public float clampHeight(float h) {
        return Math.clamp(h, minHeight, Math.max(minHeight, maxHeight));
    }
}
