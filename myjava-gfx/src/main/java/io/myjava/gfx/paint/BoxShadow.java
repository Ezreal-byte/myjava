package io.myjava.gfx.paint;

public record BoxShadow(
        float offsetX,
        float offsetY,
        float blurRadius,
        float spread,
        Color color
) {
    public static final BoxShadow NONE = new BoxShadow(0, 0, 0, 0, Color.TRANSPARENT);

    public boolean isVisible() {
        return !color.isTransparent() && (blurRadius > 0f || spread > 0f || offsetX != 0f || offsetY != 0f);
    }
}
