package io.myjava.platform.macos;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.platform.GraphicsSurface;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * macOS Metal GPU surface ({@code Metal.framework} + {@code CAMetalLayer}) via pure Java 25 FFM.
 * Creates {@code MTLCreateSystemDefaultDevice}, attaches a {@code CAMetalLayer} (BGRA8Unorm) to the
 * Cocoa {@code NSView}, uploads frames to {@code MTLTexture} via {@code replaceRegion:}, and presents
 * through {@code MTLCommandBuffer::presentDrawable:}.
 */
public final class MetalGpuSurface implements GraphicsSurface {
    private static final long MTL_PIXEL_FORMAT_BGRA8_UNORM = 80L;

    // MTLRegion { MTLOrigin(3 * uint64), MTLSize(3 * uint64) } = 48 bytes
    public static final StructLayout MTL_REGION = MemoryLayout.structLayout(
            JAVA_LONG.withName("x"), JAVA_LONG.withName("y"), JAVA_LONG.withName("z"),
            JAVA_LONG.withName("w"), JAVA_LONG.withName("h"), JAVA_LONG.withName("d"));

    private final Arena arena = Arena.ofConfined();
    private final ObjCRuntime objc;
    private final MemorySegment mtlDevice;
    private final MemorySegment commandQueue;
    private final MemorySegment metalLayer;
    private final CpuRasterizer rasterizer;
    private final MethodHandle mhReplaceRegion;
    private MemorySegment stagingNative;
    private int stagingCap = 0;

    public MetalGpuSurface(ObjCRuntime objc, MemorySegment nsView, int widthPx, int heightPx) {
        this.objc = objc;
        this.rasterizer = new CpuRasterizer(Math.max(1, widthPx), Math.max(1, heightPx));

        Linker linker = Linker.nativeLinker();
        SymbolLookup metalLib = SymbolLookup.libraryLookup(
                "/System/Library/Frameworks/Metal.framework/Metal", arena);
        SymbolLookup objcLib = SymbolLookup.libraryLookup("/usr/lib/libobjc.A.dylib", arena);

        try {
            MethodHandle createDev = linker.downcallHandle(
                    metalLib.find("MTLCreateSystemDefaultDevice").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS));
            this.mtlDevice = (MemorySegment) createDev.invokeExact();
            if (mtlDevice.address() == 0L) {
                throw new IllegalStateException("MTLCreateSystemDefaultDevice returned NULL");
            }
            this.commandQueue = objc.msgPtr(mtlDevice, "newCommandQueue");
            this.metalLayer = objc.msgPtr(objc.cls("CAMetalLayer"), "layer");
            objc.msgVoid(metalLayer, "setDevice:", mtlDevice);
            objc.msgVoidLong(metalLayer, "setPixelFormat:", MTL_PIXEL_FORMAT_BGRA8_UNORM);
            objc.msgVoidBool(metalLayer, "setFramebufferOnly:", false);

            // Attach CAMetalLayer to NSView
            objc.msgVoidBool(nsView, "setWantsLayer:", true);
            objc.msgVoid(nsView, "setLayer:", metalLayer);

            this.mhReplaceRegion = linker.downcallHandle(
                    objcLib.find("objc_msgSend").orElseThrow(),
                    FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, MTL_REGION, JAVA_LONG, ADDRESS, JAVA_LONG));
        } catch (RuntimeException e) {
            arena.close();
            throw e;
        } catch (Throwable t) {
            arena.close();
            throw new RuntimeException("Failed to initialize Metal GPU surface", t);
        }
    }

    @Override public String backendName() { return "macOS · Cocoa + Metal + CoreText (GPU)"; }
    @Override public boolean isGpuAccelerated() { return true; }

    @Override
    public Canvas beginFrame(float logicalWidth, float logicalHeight, float dpiScale) {
        return rasterizer.beginFrame(dpiScale);
    }

    @Override
    public void endFrame() {
        try {
            MemorySegment drawable = objc.msgPtr(metalLayer, "nextDrawable");
            if (drawable.address() == 0L) return;
            MemorySegment texture = objc.msgPtr(drawable, "texture");
            PixelBuffer buf = rasterizer.buffer();
            int count = buf.width() * buf.height();
            if (stagingNative == null || count > stagingCap) {
                stagingCap = Math.max(count, 1024);
                stagingNative = arena.allocate(ValueLayout.JAVA_INT, stagingCap);
            }
            MemorySegment.copy(buf.pixels(), 0, stagingNative, ValueLayout.JAVA_INT, 0, count);

            try (Arena scratch = Arena.ofConfined()) {
                MemorySegment region = scratch.allocate(MTL_REGION);
                region.set(JAVA_LONG, 0, 0L);
                region.set(JAVA_LONG, 8, 0L);
                region.set(JAVA_LONG, 16, 0L);
                region.set(JAVA_LONG, 24, buf.width());
                region.set(JAVA_LONG, 32, buf.height());
                region.set(JAVA_LONG, 40, 1L);
                mhReplaceRegion.invokeExact(
                        texture, objc.sel("replaceRegion:mipmapLevel:withBytes:bytesPerRow:"),
                        region, 0L, stagingNative, (long) buf.width() * 4L);
            }
            MemorySegment cmdBuf = objc.msgPtr(commandQueue, "commandBuffer");
            objc.msgVoid(cmdBuf, "presentDrawable:", drawable);
            objc.msgVoid(cmdBuf, "commit");
        } catch (Throwable ignored) {}
    }

    @Override
    public void resize(int pixelWidth, int pixelHeight) {
        if (pixelWidth > 0 && pixelHeight > 0) {
            rasterizer.resize(pixelWidth, pixelHeight);
        }
    }

    @Override
    public void close() {
        arena.close();
    }
}
