package io.myjava.gfx.paint;

public record Stroke(Color color, float width) {
    public static final Stroke NONE = new Stroke(Color.TRANSPARENT, 0f);

    public boolean isVisible() {
        return width > 0f && !color.isTransparent();
    }
}
