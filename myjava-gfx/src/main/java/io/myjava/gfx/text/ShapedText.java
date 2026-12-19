package io.myjava.gfx.text;

import io.myjava.gfx.geom.Size;

import java.util.List;

/**
 * Immutable shaped text layout produced by a {@link TextShaper}.
 */
public interface ShapedText {
    String text();
    FontSpec font();
    float maxWidth();
    TextAlign align();
    float width();
    float height();
    float lineHeight();
    List<TextLine> lines();

    default Size size() {
        return new Size(width(), height());
    }

    /**
     * Hit-tests a local (x, y) point against the shaped text and returns the nearest UTF-16 character index.
     */
    int hitTestPoint(float x, float y);

    /**
     * Returns the caret X offset (relative to layout origin) for the given UTF-16 character index.
     */
    float caretXForIndex(int index);

    /**
     * Returns the caret Y offset (top of line, relative to layout origin) for the given UTF-16 character index.
     */
    float caretYForIndex(int index);
}
