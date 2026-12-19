package io.myjava.gfx.paint;

public record LinearGradient(
        float startX,
        float startY,
        float endX,
        float endY,
        Color startColor,
        Color endColor
) {
    public static LinearGradient horizontal(Color start, Color end) {
        return new LinearGradient(0f, 0f, 1f, 0f, start, end);
    }

    public static LinearGradient vertical(Color start, Color end) {
        return new LinearGradient(0f, 0f, 0f, 1f, start, end);
    }

    public static LinearGradient diagonal(Color start, Color end) {
        return new LinearGradient(0f, 0f, 1f, 1f, start, end);
    }
}
