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
import java.util.Locale;
import java.util.Map;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Pure Java 25 FFM binding to Windows DirectWrite (dwrite.dll) with bounded LRU caches
 * for {@link ShapedText} metrics and native {@code IDWriteTextLayout} COM objects to minimize
 * per-frame allocations and native memory overhead.
 */
public final class DirectWriteTextShaper implements TextShaper, AutoCloseable {
    private static final int DWRITE_FACTORY_TYPE_SHARED = 0;
    private static final int DWRITE_FONT_STRETCH_NORMAL = 5;
    private static final int DWRITE_FONT_STYLE_NORMAL = 0;
    private static final int DWRITE_FONT_STYLE_ITALIC = 2;
    private static final int DWRITE_WORD_WRAPPING_WRAP = 0;
    private static final int DWRITE_WORD_WRAPPING_NO_WRAP = 1;

    private static final int VT_CREATE_TEXT_FORMAT = 15;
    private static final int VT_CREATE_TEXT_LAYOUT = 18;
    private static final int VT_SET_TEXT_ALIGNMENT = 3;
    private static final int VT_SET_WORD_WRAPPING = 5;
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

    private record FormatKey(FontSpec font, boolean wrap) {}
    private record LayoutKey(String text, FontSpec font, int quantizedMaxW, boolean wrap) {}

    private final Arena libArena = Arena.ofShared();
    private final MemorySegment factory;
    private final MethodHandle mhCreateFormat;
    private final MethodHandle mhCreateLayout;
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

    private final Map<LayoutKey, DirectWriteShapedText> shapedCache = new LinkedHashMap<>(128, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<LayoutKey, DirectWriteShapedText> eldest) {
            return size() > 256;
        }
    };

    private final Map<LayoutKey, MemorySegment> layoutCache = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<LayoutKey, MemorySegment> eldest) {
            if (size() > 128) {
                ComSupport.release(eldest.getValue());
                return true;
            }
            return false;
        }
    };

    public DirectWriteTextShaper() {
        SymbolLookup dwrite = SymbolLookup.libraryLookup("dwrite.dll", libArena);
        MethodHandle createFactory = Linker.nativeLinker().downcallHandle(
                dwrite.find("DWriteCreateFactory")
                        .orElseThrow(() -> new UnsatisfiedLinkError("Missing DWriteCreateFactory")),
                DWRITE_CREATE_FACTORY_DESC
        );
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment iid = ComSupport.guid(scratch,
                    0xb859ee5a, 0xd838, 0x4b5b,
                    0xa2, 0xe8, 0x1a, 0xdc, 0x7d, 0x93, 0xdb, 0x48);
            MemorySegment outFactory = scratch.allocate(ADDRESS);
            int hr = (int) createFactory.invokeExact(DWRITE_FACTORY_TYPE_SHARED, iid, outFactory);
            ComSupport.checkHr(hr, "DWriteCreateFactory");
            this.factory = outFactory.get(ADDRESS, 0);
            this.mhCreateFormat = ComSupport.vtableHandle(factory, VT_CREATE_TEXT_FORMAT, CREATE_TEXT_FORMAT_DESC);
            this.mhCreateLayout = ComSupport.vtableHandle(factory, VT_CREATE_TEXT_LAYOUT, CREATE_TEXT_LAYOUT_DESC);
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

    private static LayoutKey keyFor(String text, FontSpec font, float maxWidth, TextAlign align, boolean wrap) {
        int qW = wrap ? Math.round(maxWidth * 2f) : -1;
        return new LayoutKey(text, font, qW, wrap);
    }

    @Override
    public synchronized ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align) {
        String safe = text == null ? "" : text;
        boolean wrap = Float.isFinite(maxWidth) && maxWidth > 0f && maxWidth < 1_000_000f;
        LayoutKey key = keyFor(safe, font, maxWidth, align, wrap);
        DirectWriteShapedText cached = shapedCache.get(key);
        if (cached != null) return cached;

        float layoutMaxW = wrap ? maxWidth : 100_000f;
        MemorySegment layout = getOrCreateCachedLayout(safe, font, layoutMaxW, align, wrap);
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment metrics = scratch.allocate(36, 4);
            MethodHandle getMetrics = ComSupport.vtableHandle(layout, VT_GET_METRICS, GET_METRICS_DESC);
            int hr = (int) getMetrics.invokeExact(layout, metrics);
            ComSupport.checkHr(hr, "IDWriteTextLayout::GetMetrics");

            float w = Math.max(metrics.get(JAVA_FLOAT, 8), metrics.get(JAVA_FLOAT, 12));
            float h = Math.max(metrics.get(JAVA_FLOAT, 16), font.size() * 1.35f);
            int lineCount = Math.max(1, metrics.get(JAVA_INT, 32));
            float lineHeight = h / lineCount;

            DirectWriteShapedText result = new DirectWriteShapedText(
                    this, safe, font, maxWidth, align, wrap, w, h, lineHeight);
            if (safe.length() <= 512) {
                shapedCache.put(key, result);
            }
            return result;
        } catch (Throwable t) {
            return FallbackTextShaper.INSTANCE.shape(safe, font, maxWidth, align);
        }
    }

    /**
     * Returns a cached native IDWriteTextLayout owned by this shaper. Do NOT release the returned pointer.
     */
    public synchronized MemorySegment getOrCreateCachedLayout(String text, FontSpec font, float maxWidth, TextAlign align, boolean wrap) {
        String safe = text == null ? "" : text;
        LayoutKey key = keyFor(safe, font, maxWidth, align, wrap);
        MemorySegment cached = layoutCache.get(key);
        if (cached != null) return cached;

        MemorySegment created = createRawTextLayout(safe, font, maxWidth, align, wrap);
        layoutCache.put(key, created);
        return created;
    }

    private MemorySegment createRawTextLayout(String text, FontSpec font, float maxWidth, TextAlign align, boolean wrap) {
        MemorySegment format = getOrCreateFormat(font, align, wrap);
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment wStr = ComSupport.utf16(scratch, text);
            MemorySegment outLayout = scratch.allocate(ADDRESS);
            float effectiveW = (Float.isFinite(maxWidth) && maxWidth > 0f && maxWidth < 1_000_000f) ? maxWidth : 100_000f;
            int hr = (int) mhCreateLayout.invokeExact(factory, wStr, text.length(), format, effectiveW, 100_000f, outLayout);
            ComSupport.checkHr(hr, "IDWriteFactory::CreateTextLayout");
            return outLayout.get(ADDRESS, 0);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("CreateTextLayout failed", t);
        }
    }

    private static int normalizeDirectWriteWeight(FontSpec font) {
        int w = font.weight();
        // Segoe UI has no 500 (Medium) face and falls back to 400, whereas DirectWrite's CJK
        // fallback (Microsoft YaHei UI, which only ships 400 Regular & 700 Bold) snaps 500 UP to 700 Bold,
        // causing mixed Latin/CJK strings (e.g. "搜索... (Ctrl+K)") to render thick Bold CJK next to thin Latin.
        // Normalizing <= 500 to 400 keeps Latin and CJK stroke weights completely balanced across buttons & nav.
        if (w > 400 && w <= 500) {
            return 400;
        }
        return w;
    }

    private MemorySegment getOrCreateFormat(FontSpec font, TextAlign align, boolean wrap) {
        int effectiveWeight = normalizeDirectWriteWeight(font);
        FontSpec normFont = effectiveWeight == font.weight() ? font : font.withWeight(effectiveWeight);
        FormatKey key = new FormatKey(normFont, wrap);
        MemorySegment cached = formatCache.get(key);
        if (cached != null) return cached;

        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment familyW = ComSupport.utf16(scratch, normFont.family());
            String localeTag = Locale.getDefault().toLanguageTag();
            if (localeTag == null || localeTag.isEmpty() || "und".equals(localeTag)) {
                localeTag = "zh-CN";
            }
            MemorySegment localeW = ComSupport.utf16(scratch, localeTag);
            MemorySegment outFmt = scratch.allocate(ADDRESS);
            int style = normFont.italic() ? DWRITE_FONT_STYLE_ITALIC : DWRITE_FONT_STYLE_NORMAL;

            int hr = (int) mhCreateFormat.invokeExact(
                    factory, familyW, MemorySegment.NULL, normFont.weight(), style,
                    DWRITE_FONT_STRETCH_NORMAL, normFont.size(), localeW, outFmt);
            ComSupport.checkHr(hr, "IDWriteFactory::CreateTextFormat");
            MemorySegment fmt = outFmt.get(ADDRESS, 0);

            // Always use DWRITE_TEXT_ALIGNMENT_LEADING (0): MyJava's Canvas.drawText(shaped, x, y)
            // contract positions the glyph run's visual left edge at x (matching CpuRasterizer).
            int _hr1 = (int) ComSupport.vtableHandle(fmt, VT_SET_TEXT_ALIGNMENT, SET_INT_DESC).invokeExact(fmt, 0);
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

    synchronized int hitTestPoint(DirectWriteShapedText st, float x, float y) {
        if (st.text().isEmpty()) return 0;
        MemorySegment layout = getOrCreateCachedLayout(st.text(), st.font(), st.maxWidth(), st.align(), st.wrap());
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment isTrailing = scratch.allocate(JAVA_INT);
            MemorySegment isInside = scratch.allocate(JAVA_INT);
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
        }
    }

    synchronized float[] caretPos(DirectWriteShapedText st, int index) {
        if (st.text().isEmpty()) return new float[]{0f, 0f};
        int clamped = Math.clamp(index, 0, st.text().length());
        boolean trailing = clamped == st.text().length() && clamped > 0;
        int queryIdx = trailing ? clamped - 1 : clamped;
        MemorySegment layout = getOrCreateCachedLayout(st.text(), st.font(), st.maxWidth(), st.align(), st.wrap());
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
        }
    }

    @Override
    public synchronized void close() {
        if (closed) return;
        closed = true;
        for (MemorySegment layout : layoutCache.values()) {
            ComSupport.release(layout);
        }
        layoutCache.clear();
        shapedCache.clear();
        for (MemorySegment fmt : formatCache.values()) {
            ComSupport.release(fmt);
        }
        formatCache.clear();
        ComSupport.release(factory);
        libArena.close();
    }

    public static final class DirectWriteShapedText implements ShapedText {
        private final DirectWriteTextShaper shaper;
        private final String text;
        private final FontSpec font;
        private final float maxWidth;
        private final TextAlign align;
        private final boolean wrap;
        private final float width;
        private final float height;
        private final float lineHeight;
        private List<TextLine> lazyLines;

        DirectWriteShapedText(
                DirectWriteTextShaper shaper, String text, FontSpec font,
                float maxWidth, TextAlign align, boolean wrap,
                float width, float height, float lineHeight
        ) {
            this.shaper = shaper;
            this.text = text;
            this.font = font;
            this.maxWidth = maxWidth;
            this.align = align;
            this.wrap = wrap;
            this.width = width;
            this.height = height;
            this.lineHeight = lineHeight;
        }

        @Override public String text() { return text; }
        @Override public FontSpec font() { return font; }
        @Override public float maxWidth() { return maxWidth; }
        @Override public TextAlign align() { return align; }
        public boolean wrap() { return wrap; }
        @Override public float width() { return width; }
        @Override public float height() { return height; }
        @Override public float lineHeight() { return lineHeight; }

        @Override
        public List<TextLine> lines() {
            if (lazyLines == null) {
                lazyLines = FallbackTextShaper.INSTANCE.shape(text, font, maxWidth, align).lines();
            }
            return lazyLines;
        }

        @Override public int hitTestPoint(float x, float y) { return shaper.hitTestPoint(this, x, y); }
        @Override public float caretXForIndex(int index) { return shaper.caretPos(this, index)[0]; }
        @Override public float caretYForIndex(int index) { return shaper.caretPos(this, index)[1]; }
    }
}
