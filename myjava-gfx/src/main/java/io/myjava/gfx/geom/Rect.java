package io.myjava.gfx.geom;

public record Rect(float x, float y, float width, float height) {
    public static final Rect EMPTY = new Rect(0f, 0f, 0f, 0f);

    public Rect {
        if (width < 0f) width = 0f;
        if (height < 0f) height = 0f;
    }

    public static Rect of(float x, float y, float width, float height) {
        return new Rect(x, y, width, height);
    }

    public static Rect fromBounds(float left, float top, float right, float bottom) {
        return new Rect(left, top, Math.max(0f, right - left), Math.max(0f, bottom - top));
    }

    public float left() { return x; }
    public float top() { return y; }
    public float right() { return x + width; }
    public float bottom() { return y + height; }
    public float centerX() { return x + width * 0.5f; }
    public float centerY() { return y + height * 0.5f; }
    public Size size() { return new Size(width, height); }
    public Point origin() { return new Point(x, y); }

    public boolean isEmpty() {
        return width <= 0f || height <= 0f;
    }

    public boolean contains(float px, float py) {
        return !isEmpty() && px >= x && px < right() && py >= y && py < bottom();
    }

    public boolean contains(Point p) {
        return contains(p.x(), p.y());
    }

    public boolean intersects(Rect other) {
        if (isEmpty() || other.isEmpty()) return false;
        return left() < other.right() && right() > other.left()
                && top() < other.bottom() && bottom() > other.top();
    }

    public Rect intersect(Rect other) {
        if (!intersects(other)) return EMPTY;
        float l = Math.max(left(), other.left());
        float t = Math.max(top(), other.top());
        float r = Math.min(right(), other.right());
        float b = Math.min(bottom(), other.bottom());
        return fromBounds(l, t, r, b);
    }

    public Rect union(Rect other) {
        if (isEmpty()) return other;
        if (other.isEmpty()) return this;
        float l = Math.min(left(), other.left());
        float t = Math.min(top(), other.top());
        float r = Math.max(right(), other.right());
        float b = Math.max(bottom(), other.bottom());
        return fromBounds(l, t, r, b);
    }

    public Rect translate(float dx, float dy) {
        return new Rect(x + dx, y + dy, width, height);
    }

    public Rect inset(Insets insets) {
        float w = Math.max(0f, width - insets.horizontal());
        float h = Math.max(0f, height - insets.vertical());
        return new Rect(x + insets.left(), y + insets.top(), w, h);
    }

    public Rect expand(float amount) {
        return new Rect(x - amount, y - amount, width + amount * 2f, height + amount * 2f);
    }
}
