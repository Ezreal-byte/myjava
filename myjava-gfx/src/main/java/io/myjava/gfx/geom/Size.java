package io.myjava.gfx.geom;

public record Size(float width, float height) {
    public static final Size ZERO = new Size(0f, 0f);

    public Size {
        width = Math.max(0f, width);
        height = Math.max(0f, height);
    }

    public boolean isEmpty() {
        return width <= 0f || height <= 0f;
    }

    public Size scale(float factor) {
        return new Size(width * factor, height * factor);
    }
}
