package io.myjava.gfx.geom;

public record Insets(float top, float right, float bottom, float left) {
    public static final Insets ZERO = new Insets(0f, 0f, 0f, 0f);

    public static Insets all(float v) {
        return new Insets(v, v, v, v);
    }

    public static Insets symmetric(float vertical, float horizontal) {
        return new Insets(vertical, horizontal, vertical, horizontal);
    }

    public static Insets of(float top, float right, float bottom, float left) {
        return new Insets(top, right, bottom, left);
    }

    public float horizontal() { return left + right; }
    public float vertical() { return top + bottom; }
}
