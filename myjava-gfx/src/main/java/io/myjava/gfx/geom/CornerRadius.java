package io.myjava.gfx.geom;

public record CornerRadius(float topLeft, float topRight, float bottomRight, float bottomLeft) {
    public static final CornerRadius ZERO = new CornerRadius(0f, 0f, 0f, 0f);

    public static CornerRadius all(float r) {
        float clamped = Math.max(0f, r);
        return new CornerRadius(clamped, clamped, clamped, clamped);
    }

    public static CornerRadius top(float r) {
        float c = Math.max(0f, r);
        return new CornerRadius(c, c, 0f, 0f);
    }

    public boolean isZero() {
        return topLeft <= 0f && topRight <= 0f && bottomRight <= 0f && bottomLeft <= 0f;
    }

    public float uniformOrMax() {
        return Math.max(Math.max(topLeft, topRight), Math.max(bottomRight, bottomLeft));
    }
}
