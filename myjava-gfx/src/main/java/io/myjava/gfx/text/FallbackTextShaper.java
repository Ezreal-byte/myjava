package io.myjava.gfx.text;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java deterministic text shaper for Headless testing and CPU rasterizer environments.
 * Distinguishes narrow ASCII characters, wide CJK glyphs, and explicit newlines.
 */
public final class FallbackTextShaper implements TextShaper {
    public static final FallbackTextShaper INSTANCE = new FallbackTextShaper();

    @Override
    public ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align) {
        String safeText = text == null ? "" : text;
        float lineHeight = Math.max(font.size() * 1.38f, font.size() + 4f);
        List<TextLine> lines = new ArrayList<>();
        float limit = (Float.isFinite(maxWidth) && maxWidth > 0f) ? maxWidth : Float.POSITIVE_INFINITY;

        int n = safeText.length();
        if (n == 0) {
            lines.add(new TextLine("", 0, 0, 0f, 0f, lineHeight));
            return new SimpleShapedText(safeText, font, maxWidth, align, 0f, lineHeight, lineHeight, List.copyOf(lines));
        }

        int lineStart = 0;
        float currentWidth = 0f;
        float maxLineWidth = 0f;
        int lastBreakIdx = -1;
        float widthAtBreak = 0f;

        for (int i = 0; i < n; i++) {
            char c = safeText.charAt(i);
            if (c == '\n') {
                String seg = safeText.substring(lineStart, i);
                float y = lines.size() * lineHeight;
                lines.add(new TextLine(seg, lineStart, i, currentWidth, y, lineHeight));
                maxLineWidth = Math.max(maxLineWidth, currentWidth);
                lineStart = i + 1;
                currentWidth = 0f;
                lastBreakIdx = -1;
                widthAtBreak = 0f;
                continue;
            }
            if (c == '\r') {
                continue;
            }
            float cw = charAdvance(c, font);
            if (currentWidth + cw > limit && i > lineStart) {
                int breakAt = (lastBreakIdx > lineStart) ? lastBreakIdx : i;
                float lw = (lastBreakIdx > lineStart) ? widthAtBreak : currentWidth;
                String seg = safeText.substring(lineStart, breakAt);
                float y = lines.size() * lineHeight;
                lines.add(new TextLine(seg, lineStart, breakAt, lw, y, lineHeight));
                maxLineWidth = Math.max(maxLineWidth, lw);
                lineStart = (lastBreakIdx > lineStart && safeText.charAt(breakAt) == ' ') ? breakAt + 1 : breakAt;
                currentWidth = measureSpan(safeText, lineStart, i + 1, font);
                lastBreakIdx = -1;
                widthAtBreak = 0f;
            } else {
                if (c == ' ') {
                    lastBreakIdx = i;
                    widthAtBreak = currentWidth;
                }
                currentWidth += cw;
            }
        }

        String tail = safeText.substring(lineStart, n);
        float tailWidth = measureSpan(safeText, lineStart, n, font);
        lines.add(new TextLine(tail, lineStart, n, tailWidth, lines.size() * lineHeight, lineHeight));
        maxLineWidth = Math.max(maxLineWidth, tailWidth);

        float totalHeight = lines.size() * lineHeight;
        return new SimpleShapedText(safeText, font, maxWidth, align, maxLineWidth, totalHeight, lineHeight, List.copyOf(lines));
    }

    public static float charAdvance(char c, FontSpec font) {
        float base = font.size();
        if (FontSpec.MONO_FAMILY.equalsIgnoreCase(font.family())) {
            return isWideChar(c) ? base * 1.0f : base * 0.60f;
        }
        if (isWideChar(c)) {
            return base * 1.0f;
        }
        return switch (c) {
            case 'i', 'l', 'I', '!', '.', ',', ':', ';', '|', '\'' -> base * 0.30f;
            case 'f', 'j', 'r', 't', '(', ')', '[', ']', ' ' -> base * 0.36f;
            case 'm', 'w', 'M', 'W', '@' -> base * 0.78f;
            default -> Character.isUpperCase(c) ? base * 0.66f : base * 0.54f;
        };
    }

    private static float measureSpan(String s, int from, int to, FontSpec font) {
        float w = 0f;
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            if (c != '\r' && c != '\n') {
                w += charAdvance(c, font);
            }
        }
        return w;
    }

    public static boolean isWideChar(char c) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS
                || block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.HANGUL_SYLLABLES;
    }

    public record SimpleShapedText(
            String text,
            FontSpec font,
            float maxWidth,
            TextAlign align,
            float width,
            float height,
            float lineHeight,
            List<TextLine> lines
    ) implements ShapedText {

        @Override
        public int hitTestPoint(float x, float y) {
            if (lines.isEmpty()) return 0;
            int lineIdx = Math.clamp((int) Math.floor(y / lineHeight), 0, lines.size() - 1);
            TextLine line = lines.get(lineIdx);
            float cursor = 0f;
            for (int i = line.startIndex(); i < line.endIndex(); i++) {
                float adv = charAdvance(text.charAt(i), font);
                if (x < cursor + adv * 0.5f) {
                    return i;
                }
                cursor += adv;
            }
            return line.endIndex();
        }

        @Override
        public float caretXForIndex(int index) {
            int clamped = Math.clamp(index, 0, text.length());
            TextLine line = findLineForIndex(clamped);
            return measureSpan(text, line.startIndex(), Math.min(clamped, line.endIndex()), font);
        }

        @Override
        public float caretYForIndex(int index) {
            int clamped = Math.clamp(index, 0, text.length());
            return findLineForIndex(clamped).yOffset();
        }

        private TextLine findLineForIndex(int index) {
            for (int i = 0; i < lines.size(); i++) {
                TextLine line = lines.get(i);
                if (index <= line.endIndex() || i == lines.size() - 1) {
                    return line;
                }
            }
            return lines.getLast();
        }
    }
}
