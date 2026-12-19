package io.myjava.gfx.text;

public record FontSpec(
        String family,
        float size,
        int weight,
        boolean italic
) {
    public static final int WEIGHT_REGULAR = 400;
    public static final int WEIGHT_MEDIUM = 500;
    public static final int WEIGHT_SEMIBOLD = 600;
    public static final int WEIGHT_BOLD = 700;

    public static final String DEFAULT_FAMILY = "Segoe UI";
    public static final String MONO_FAMILY = "Consolas";

    public static FontSpec of(float size) {
        return new FontSpec(DEFAULT_FAMILY, size, WEIGHT_REGULAR, false);
    }

    public static FontSpec of(float size, int weight) {
        return new FontSpec(DEFAULT_FAMILY, size, weight, false);
    }

    public static FontSpec mono(float size) {
        return new FontSpec(MONO_FAMILY, size, WEIGHT_REGULAR, false);
    }

    public FontSpec withSize(float newSize) {
        return new FontSpec(family, newSize, weight, italic);
    }

    public FontSpec withWeight(int newWeight) {
        return new FontSpec(family, size, newWeight, italic);
    }

    public FontSpec withFamily(String newFamily) {
        return new FontSpec(newFamily, size, weight, italic);
    }

    public FontSpec withItalic(boolean newItalic) {
        return new FontSpec(family, size, weight, newItalic);
    }
}
