package io.myjava.gfx.text;

public record TextLine(
        String text,
        int startIndex,
        int endIndex,
        float width,
        float yOffset,
        float height
) {}
