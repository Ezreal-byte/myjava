package io.myjava.platform.macos;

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
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * macOS CoreText FFM text shaper ({@code CoreText.framework} + {@code CoreFoundation.framework})
 * with automatic fallback to {@link FallbackTextShaper} when CoreText is unavailable.
 */
public final class CoreTextShaper implements TextShaper, AutoCloseable {
    private static final int K_CF_STRING_ENCODING_UTF8 = 0x08000100;

    private final Arena arena = Arena.ofShared();
    private final boolean nativeReady;
    private MethodHandle mhCfStringCreate;
    private MethodHandle mhCfRelease;
    private MethodHandle mhCtFontCreate;
    private MethodHandle mhCfAttrCreate;
    private MethodHandle mhCtLineCreate;
    private MethodHandle mhCtLineBounds;

    public CoreTextShaper() {
        boolean ready = false;
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup cf = SymbolLookup.libraryLookup(
                    "/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation", arena);
            SymbolLookup ct = SymbolLookup.libraryLookup(
                    "/System/Library/Frameworks/CoreText.framework/CoreText", arena);
            mhCfStringCreate = linker.downcallHandle(cf.find("CFStringCreateWithCString").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, JAVA_INT));
            mhCfRelease = linker.downcallHandle(cf.find("CFRelease").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS));
            mhCtFontCreate = linker.downcallHandle(ct.find("CTFontCreateWithName").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_DOUBLE, ADDRESS));
            mhCfAttrCreate = linker.downcallHandle(cf.find("CFAttributedStringCreate").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS));
            mhCtLineCreate = linker.downcallHandle(ct.find("CTLineCreateWithAttributedString").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS));
            mhCtLineBounds = linker.downcallHandle(ct.find("CTLineGetTypographicBounds").orElseThrow(),
                    FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
            ready = true;
        } catch (Throwable ignored) {}
        this.nativeReady = ready;
    }

    public boolean isNativeAvailable() { return nativeReady; }

    @Override
    public ShapedText shape(String text, FontSpec font, float maxWidth, TextAlign align) {
        ShapedText base = FallbackTextShaper.INSTANCE.shape(text, font, maxWidth, align);
        if (!nativeReady || text == null || text.isEmpty() || text.contains("\n")) {
            return base;
        }
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment cfStr = (MemorySegment) mhCfStringCreate.invokeExact(
                    MemorySegment.NULL, scratch.allocateFrom(text), K_CF_STRING_ENCODING_UTF8);
            MemorySegment cfAttr = (MemorySegment) mhCfAttrCreate.invokeExact(
                    MemorySegment.NULL, cfStr, MemorySegment.NULL);
            MemorySegment ctLine = (MemorySegment) mhCtLineCreate.invokeExact(cfAttr);
            MemorySegment asc = scratch.allocate(JAVA_DOUBLE);
            MemorySegment desc = scratch.allocate(JAVA_DOUBLE);
            MemorySegment lead = scratch.allocate(JAVA_DOUBLE);
            double width = (double) mhCtLineBounds.invokeExact(ctLine, asc, desc, lead);
            double height = Math.max(font.size() * 1.35, asc.get(JAVA_DOUBLE, 0) + desc.get(JAVA_DOUBLE, 0) + lead.get(JAVA_DOUBLE, 0));
            mhCfRelease.invokeExact(ctLine);
            mhCfRelease.invokeExact(cfAttr);
            mhCfRelease.invokeExact(cfStr);
            if (width > 0) {
                return new FallbackTextShaper.SimpleShapedText(
                        text, font, maxWidth, align,
                        (float) width, (float) height, (float) height, base.lines());
            }
        } catch (Throwable ignored) {}
        return base;
    }

    @Override
    public void close() {
        arena.close();
    }
}
