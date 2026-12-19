package io.myjava.platform.win32;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.gfx.text.TextLine;
import io.myjava.gfx.text.TextShaper;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Pure Java 25 FFM binding to Windows DirectWrite (dwrite.dll) for OS-native text shaping,
 * CJK/ClearType metrics, and caret hit-testing.
 */
public final class DirectWriteTextShaper implements TextShaper, AutoCloseable {
    private static final int DWRITE_FACTORY_TYPE_SHARED = 0;
    private static final int DWRITE_FONT_STRETCH_NORMAL = 5;
    private static final int DWRITE_FONT_STYLE_NORMAL = 0;
    private static final int DWRITE_FONT_STYLE_ITALIC = 2;
    private static final int DWRITE_WORD_WRAPPING_WRAP = 0;
    private static final int DWRITE_WORD_WRAPPING_NO_WRAP = 1;

    // IDWriteFactory vtable indices
    private static final int VT_CREATE_TEXT_FORMAT = 15;
    private static final int VT_CREATE_TEXT_LAYOUT = 18;

    // IDWriteTextFormat vtable indices
    private static final int VT_SET_TEXT_ALIGNMENT = 3;
    private static final int VT_SET_WORD_WRAPPING = 5;

    // IDWriteTextLayout vtable indices
    private static final int VT_GET_METRICS = 60;
    private static final int VT_HIT_TEST_POINT = 64;
    private static final int VT_HIT_TEST_TEXT_POSITION = 65;

    private static final FunctionDescriptor DWRITE_CREATE_FACTORY_DESC =
            FunctionDescriptor.of(JAVA_INT, JAVA_INT, ADDRESS, ADDRESS);
    private static final FunctionDescriptor CREATE_TEXT_FORMAT_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_FLOAT, ADDRESS, ADDRESS);
    private static final FunctionDescriptor CREATE_TEXT_LAYOUT_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, ADDRESS, JAVA_FLOAT, JAVA_FLOAT, ADDRESS);
    private static final FunctionDescriptor SET_INT_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT);
    private static final FunctionDescriptor GET_METRICS_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS);
    private static final FunctionDescriptor HIT_TEST_POINT_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_FLOAT, JAVA_FLOAT, ADDRESS, ADDRESS, ADDRESS);
    private static final FunctionDescriptor HIT_TEST_POS_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, ADDRESS, ADDRESS, ADDRESS);

    private final Arena libArena = Arena.ofShared();
    private final MemorySegment factory;
    private boolean closed = false;
    private final Map<FormatKey, MemorySegment> formatCache = new LinkedHashMap<>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<FormatKey, MemorySegment> eldest) {
            if (size() > 48) {
                ComSupport.release(eldest.getValue());
                return true;
            }
            return false;
        }
    };

    private record FormatKey(FontSpec font, TextAlign align, boolean wrap) {}

    public DirectWriteTextShaper() {
        SymbolLookup dwrite = SymbolLookup.libraryLookup("dwrite.dll", libArena);
        MethodHandle createFactory = Linker.nativeLinker().downcallHandle(
                dwrite.find("DWriteCreateFactory")
                        .orElseThrow(() -> new UnsatisfiedLinkError("Missing DWriteCreateFactory")),
                DWRITE_CREATE_FACTORY_DESC
        );
        try (Arena scratch = Arena.ofConfined()) {
            // IID_IDWriteFactory = {b859ee5a-d838-4b5b-a2e8-1adc7d93db48}
            MemorySegment iid = ComSupport.guid(scratch,
                    0xb859ee5a, 0xd838, 0x4b5b,
                    0xa2, 0xe8, 0x1a, 0xdc, 0x7d, 0x93, 0xdb, 0x48);
            MemorySegment outFactory = scratch.allocate(ADDRESS);
            int hr = (int) createFactory.invokeExact(DWRITE_FACTORY_TYPE_SHARED, iid, outFactory);
            ComSupport.checkHr(hr, "DWriteCreateFactory");
            this.factory = outFactory.get(ADDRESS, 0);
        } catch (RuntimeException e) {
            libArena.close();
            throw e;
        } catch (Throwable t) {
            libArena.close();
            throw new RuntimeException("Failed to create IDWriteFactory", t);
        }
    }

    public MemorySegment factory() {
        return factory;
    }

    @Override
    public synchronized ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align) {
        String safe = text == null ? "" : text;
        boolean wrap = Float.isFinite(maxWidth) && maxWidth > 0f && maxWidth < 1_000_000f;
        float layoutMaxW = wrap ? maxWidth : 100_000f;

        MemorySegment layout = createTextLayout(safe, font, layoutMaxW, align, wrap);
        try (Arena scratch = Arena.ofConfined()) {
            // DWRITE_TEXT_METRICS is 9 floats/uints = 36 bytes:
            // left(0), top(4), width(8), widthIncludingTrailingWhitespace(12), height(16),
            // layoutWidth(20), layoutHeight(24), maxBidiReorderingDepth(28), lineCount(32)
            MemorySegment metrics = scratch.allocate(36, 4);
            MethodHandle getMetrics = ComSupport.vtableHandle(layout, VT_GET_METRICS, GET_METRICS_DESC);
            int hr = (int) getMetrics.invokeExact(layout, metrics);
            ComSupport.checkHr(hr, "IDWriteTextLayout::GetMetrics");

            float w = Math.max(metrics.get(JAVA_FLOAT, 8), metrics.get(JAVA_FLOAT, 12));
            float h = Math.max(metrics.get(JAVA_FLOAT, 16), font.size() * 1.35f);
            int lineCount = Math.max(1, metrics.get(JAVA_INT, 32));
            float lineHeight = h / lineCount;

            // Keep Fallback line split for metadata while using exact DirectWrite geometry & hit-testing
            List<TextLine> lines = FallbackTextShaper.INSTANCE.shape(safe, font, maxWidth, align).lines();
            return new DirectWriteShapedText(this, safe, font, maxWidth, align, wrap, w, h, lineHeight, lines);
        } catch (Throwable t) {
            return FallbackTextShaper.INSTANCE.shape(safe, font, maxWidth, align);
        } finally {
            ComSupport.release(layout);
        }
    }

    /**
     * Creates a fresh native IDWriteTextLayout for Direct2D DrawTextLayout or hit-testing.
     * Caller MUST call {@link ComSupport#release(MemorySegment)} when done.
     */
    public synchronized MemorySegment createTextLayout(String text, FontSpec font, float maxWidth, TextAlign align, boolean wrap) {
        String safe = text == null ? "" : text;
        MemorySegment format = getOrCreateFormat(font, align, wrap);
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment wStr = ComSupport.utf16(scratch, safe);
            MemorySegment outLayout = scratch.allocate(ADDRESS);
            MethodHandle createLayout = ComSupport.vtableHandle(factory, VT_CREATE_TEXT_LAYOUT, CREATE_TEXT_LAYOUT_DESC);
            float effectiveW = (Float.isFinite(maxWidth) && maxWidth > 0f && maxWidth < 1_000_000f) ? maxWidth : 100_000f;
            int hr = (int) createLayout.invokeExact(factory, wStr, safe.length(), format, effectiveW, 100_000f, outLayout);
            ComSupport.checkHr(hr, "IDWriteFactory::CreateTextLayout");
            return outLayout.get(ADDRESS, 0);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("CreateTextLayout failed", t);
        }
    }

    private MemorySegment getOrCreateFormat(FontSpec font, TextAlign align, boolean wrap) {
        FormatKey key = new FormatKey(font, align, wrap);
        MemorySegment cached = formatCache.get(key);
        if (cached != null) return cached;

        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment familyW = ComSupport.utf16(scratch, font.family());
            MemorySegment localeW = ComSupport.utf16(scratch, "en-US");
            MemorySegment outFmt = scratch.allocate(ADDRESS);
            int style = font.italic() ? DWRITE_FONT_STYLE_ITALIC : DWRITE_FONT_STYLE_NORMAL;

            MethodHandle createFmt = ComSupport.vtableHandle(factory, VT_CREATE_TEXT_FORMAT, CREATE_TEXT_FORMAT_DESC);
            int hr = (int) createFmt.invokeExact(
                    factory, familyW, MemorySegment.NULL, font.weight(), style,
                    DWRITE_FONT_STRETCH_NORMAL, font.size(), localeW, outFmt);
            ComSupport.checkHr(hr, "IDWriteFactory::CreateTextFormat");
            MemorySegment fmt = outFmt.get(ADDRESS, 0);

            int dwAlign = switch (align) {
                case LEFT -> 0;
                case RIGHT -> 1;
                case CENTER -> 2;
            };
            int _hr1 = (int) ComSupport.vtableHandle(fmt, VT_SET_TEXT_ALIGNMENT, SET_INT_DESC).invokeExact(fmt, dwAlign);
            int _hr2 = (int) ComSupport.vtableHandle(fmt, VT_SET_WORD_WRAPPING, SET_INT_DESC)
                    .invokeExact(fmt, wrap ? DWRITE_WORD_WRAPPING_WRAP : DWRITE_WORD_WRAPPING_NO_WRAP);

            formatCache.put(key, fmt);
            return fmt;
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("CreateTextFormat failed", t);
        }
    }

    int hitTestPoint(DirectWriteShapedText st, float x, float y) {
        if (st.text().isEmpty()) return 0;
        MemorySegment layout = createTextLayout(st.text(), st.font(), st.maxWidth(), st.align(), st.wrap());
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment isTrailing = scratch.allocate(JAVA_INT);
            MemorySegment isInside = scratch.allocate(JAVA_INT);
            // DWRITE_HIT_TEST_METRICS: textPosition(0), length(4), left(8), top(12), width(16), height(20), bidiLevel(24), isText(28), isTrimmed(32) = 36 bytes
            MemorySegment htm = scratch.allocate(36, 4);
            MethodHandle mh = ComSupport.vtableHandle(layout, VT_HIT_TEST_POINT, HIT_TEST_POINT_DESC);
            int hr = (int) mh.invokeExact(layout, x, y, isTrailing, isInside, htm);
            if (hr < 0) return 0;
            int pos = htm.get(JAVA_INT, 0);
            int len = htm.get(JAVA_INT, 4);
            if (isTrailing.get(JAVA_INT, 0) != 0) {
                pos += Math.max(1, len);
            }
            return Math.clamp(pos, 0, st.text().length());
        } catch (Throwable t) {
            return 0;
        } finally {
            ComSupport.release(layout);
        }
    }

    float[] caretPos(DirectWriteShapedText st, int index) {
        if (st.text().isEmpty()) return new float[]{0f, 0f};
        int clamped = Math.clamp(index, 0, st.text().length());
        boolean trailing = clamped == st.text().length() && clamped > 0;
        int queryIdx = trailing ? clamped - 1 : clamped;
        MemorySegment layout = createTextLayout(st.text(), st.font(), st.maxWidth(), st.align(), st.wrap());
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment px = scratch.allocate(JAVA_FLOAT);
            MemorySegment py = scratch.allocate(JAVA_FLOAT);
            MemorySegment htm = scratch.allocate(36, 4);
            MethodHandle mh = ComSupport.vtableHandle(layout, VT_HIT_TEST_TEXT_POSITION, HIT_TEST_POS_DESC);
            int hr = (int) mh.invokeExact(layout, queryIdx, trailing ? 1 : 0, px, py, htm);
            if (hr < 0) return new float[]{0f, 0f};
            return new float[]{px.get(JAVA_FLOAT, 0), py.get(JAVA_FLOAT, 0)};
        } catch (Throwable t) {
            return new float[]{0f, 0f};
        } finally {
            ComSupport.release(layout);
        }
    }

    @Override
    public synchronized void close() {
        if (closed) return;
        closed = true;
        for (MemorySegment fmt : formatCache.values()) {
            ComSupport.release(fmt);
        }
        formatCache.clear();
        ComSupport.release(factory);
        libArena.close();
    }

    public record DirectWriteShapedText(
            DirectWriteTextShaper shaper,
            String text,
            FontSpec font,
            float maxWidth,
            TextAlign align,
            boolean wrap,
            float width,
            float height,
            float lineHeight,
            List<TextLine> lines
    ) implements ShapedText {

        @Override
        public int hitTestPoint(float x, float y) {
            return shaper.hitTestPoint(this, x, y);
        }

        @Override
        public float caretXForIndex(int index) {
            return shaper.caretPos(this, index)[0];
        }

        @Override
        public float caretYForIndex(int index) {
            return shaper.caretPos(this, index)[1];
        }
    }
}
