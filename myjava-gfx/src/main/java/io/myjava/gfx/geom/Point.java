package io.myjava.gfx.geom;

public record Point(float x, float y) {
    public static final Point ZERO = new Point(0f, 0f);

    public Point translate(float dx, float dy) {
        return new Point(x + dx, y + dy);
    }

    public float distanceTo(Point other) {
        float dx = x - other.x;
        float dy = y - other.y;
        return (float) Math.hypot(dx, dy);
    }
}
