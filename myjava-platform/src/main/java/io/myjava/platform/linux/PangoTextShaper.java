package io.myjava.platform.linux;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.gfx.text.TextShaper;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Linux Pango + Cairo FFM text shaper ({@code libpango-1.0.so.0}, {@code libpangocairo-1.0.so.0},
 * {@code libcairo.so.2}) with automatic fallback to {@link FallbackTextShaper}.
 */
public final class PangoTextShaper implements TextShaper, AutoCloseable {
    private final Arena arena = Arena.ofShared();
    private final boolean nativeReady;
    private MemorySegment cairoSurface = MemorySegment.NULL;
    private MemorySegment cairoCtx = MemorySegment.NULL;
    private MethodHandle mhCreateLayout;
    private MethodHandle mhSetText;
    private MethodHandle mhGetPixelSize;
    private MethodHandle mhFontDescFromString;
    private MethodHandle mhSetFontDesc;
    private MethodHandle mhFontDescFree;
    private MethodHandle mhUnref;

    public PangoTextShaper() {
        boolean ready = false;
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup cairo = SymbolLookup.libraryLookup("libcairo.so.2", arena);
            SymbolLookup pango = SymbolLookup.libraryLookup("libpango-1.0.so.0", arena);
            SymbolLookup pangoCairo = SymbolLookup.libraryLookup("libpangocairo-1.0.so.0", arena);
            SymbolLookup gobject = SymbolLookup.libraryLookup("libgobject-2.0.so.0", arena);

            MethodHandle surfCreate = linker.downcallHandle(cairo.find("cairo_image_surface_create").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT));
            MethodHandle ctxCreate = linker.downcallHandle(cairo.find("cairo_create").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS));
            this.cairoSurface = (MemorySegment) surfCreate.invokeExact(0 /* CAIRO_FORMAT_ARGB32 */, 1, 1);
            this.cairoCtx = (MemorySegment) ctxCreate.invokeExact(cairoSurface);

            this.mhCreateLayout = linker.downcallHandle(pangoCairo.find("pango_cairo_create_layout").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS));
            this.mhSetText = linker.downcallHandle(pango.find("pango_layout_set_text").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, JAVA_INT));
            this.mhGetPixelSize = linker.downcallHandle(pango.find("pango_layout_get_pixel_size").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS));
            this.mhFontDescFromString = linker.downcallHandle(pango.find("pango_font_description_from_string").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS));
            this.mhSetFontDesc = linker.downcallHandle(pango.find("pango_layout_set_font_description").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
            this.mhFontDescFree = linker.downcallHandle(pango.find("pango_font_description_free").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS));
            this.mhUnref = linker.downcallHandle(gobject.find("g_object_unref").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS));
            ready = true;
        } catch (Throwable ignored) {}
        this.nativeReady = ready;
    }

    public boolean isNativeAvailable() { return nativeReady; }

    @Override
    public synchronized ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align) {
        ShapedText base = FallbackTextShaper.INSTANCE.shape(text, font, maxWidth, align);
        if (!nativeReady || text == null || text.isEmpty()) return base;
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment layout = (MemorySegment) mhCreateLayout.invokeExact(cairoCtx);
            String descStr = font.family() + " " + Math.round(font.size()) + "px";
            MemorySegment fdesc = (MemorySegment) mhFontDescFromString.invokeExact(scratch.allocateFrom(descStr));
            mhSetFontDesc.invokeExact(layout, fdesc);
            mhFontDescFree.invokeExact(fdesc);

            MemorySegment utf8 = scratch.allocateFrom(text);
            mhSetText.invokeExact(layout, utf8, -1);
            MemorySegment outW = scratch.allocate(JAVA_INT);
            MemorySegment outH = scratch.allocate(JAVA_INT);
            mhGetPixelSize.invokeExact(layout, outW, outH);
            mhUnref.invokeExact(layout);

            int pw = outW.get(JAVA_INT, 0);
            int ph = outH.get(JAVA_INT, 0);
            if (pw > 0 && ph > 0) {
                return new FallbackTextShaper.SimpleShapedText(
                        text, font, maxWidth, align, pw, ph, ph, base.lines());
            }
        } catch (Throwable ignored) {}
        return base;
    }

    @Override
    public void close() {
        arena.close();
    }
}
