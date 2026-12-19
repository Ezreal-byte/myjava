package io.myjava.gfx.text;

public interface TextShaper {
    ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align);

    default ShapedText shape(String text, FontSpec font) {
        return shape(text, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
    }
}
