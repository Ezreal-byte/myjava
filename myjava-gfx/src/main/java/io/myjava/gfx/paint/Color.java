package io.myjava.gfx.paint;

/**
 * Immutable 32-bit ARGB color value.
 */
public record Color(int argb) {
    public static final Color TRANSPARENT = new Color(0x00000000);
    public static final Color BLACK = new Color(0xFF000000);
    public static final Color WHITE = new Color(0xFFFFFFFF);

    public static Color rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static Color rgba(int r, int g, int b, int a) {
        int ca = clamp255(a);
        int cr = clamp255(r);
        int cg = clamp255(g);
        int cb = clamp255(b);
        return new Color((ca << 24) | (cr << 16) | (cg << 8) | cb);
    }

    public static Color hex(String hex) {
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        return switch (s.length()) {
            case 6 -> new Color(0xFF000000 | Integer.parseInt(s, 16));
            case 8 -> {
                int r = Integer.parseInt(s.substring(0, 2), 16);
                int g = Integer.parseInt(s.substring(2, 4), 16);
                int b = Integer.parseInt(s.substring(4, 6), 16);
                int a = Integer.parseInt(s.substring(6, 8), 16);
                yield rgba(r, g, b, a);
            }
            default -> throw new IllegalArgumentException("Invalid hex color: " + hex);
        };
    }

    public int alpha() { return (argb >>> 24) & 0xFF; }
    public int red()   { return (argb >>> 16) & 0xFF; }
    public int green() { return (argb >>> 8) & 0xFF; }
    public int blue()  { return argb & 0xFF; }

    public float alphaF() { return alpha() / 255f; }
    public float redF()   { return red() / 255f; }
    public float greenF() { return green() / 255f; }
    public float blueF()  { return blue() / 255f; }

    public boolean isTransparent() {
        return alpha() == 0;
    }

    public Color withAlpha(float a) {
        return rgba(red(), green(), blue(), Math.round(Math.clamp(a, 0f, 1f) * 255f));
    }

    public Color multiplyAlpha(float factor) {
        return withAlpha(alphaF() * Math.clamp(factor, 0f, 1f));
    }

    public Color lerp(Color target, float t) {
        float k = Math.clamp(t, 0f, 1f);
        int a = Math.round(alpha() + (target.alpha() - alpha()) * k);
        int r = Math.round(red() + (target.red() - red()) * k);
        int g = Math.round(green() + (target.green() - green()) * k);
        int b = Math.round(blue() + (target.blue() - blue()) * k);
        return rgba(r, g, b, a);
    }

    public Color darken(float amount) {
        return lerp(BLACK.withAlpha(alphaF()), amount);
    }

    public Color lighten(float amount) {
        return lerp(WHITE.withAlpha(alphaF()), amount);
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
