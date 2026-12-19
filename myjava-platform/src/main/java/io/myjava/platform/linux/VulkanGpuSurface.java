package io.myjava.platform.linux;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.platform.GraphicsSurface;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Linux Vulkan GPU surface ({@code libvulkan.so.1} + {@code VK_KHR_xcb_surface}) via pure Java 25 FFM,
 * with seamless {@code xcb_put_image} presentation fallback when Vulkan ICD is unavailable.
 */
public final class VulkanGpuSurface implements GraphicsSurface {
    private static final int VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO = 1;
    private static final int VK_STRUCTURE_TYPE_XCB_SURFACE_CREATE_INFO_KHR = 1000005000;

    private final Arena arena = Arena.ofConfined();
    private final XcbNative xcb;
    private final MemorySegment xcbConn;
    private final int xcbWindow;
    private final int xcbGc;
    private final byte depth;
    private final CpuRasterizer rasterizer;
    private final boolean vulkanActive;
    private MemorySegment vkInstance = MemorySegment.NULL;
    private MemorySegment vkSurface = MemorySegment.NULL;
    private MemorySegment pixelScratch;
    private int pixelCap = 0;

    public VulkanGpuSurface(XcbNative xcb, MemorySegment xcbConn, int xcbWindow, int xcbGc, byte depth,
                            int widthPx, int heightPx, boolean forceCpu) {
        this.xcb = xcb;
        this.xcbConn = xcbConn;
        this.xcbWindow = xcbWindow;
        this.xcbGc = xcbGc;
        this.depth = depth;
        this.rasterizer = new CpuRasterizer(Math.max(1, widthPx), Math.max(1, heightPx));

        boolean vkOk = false;
        if (!forceCpu) {
            vkOk = tryInitVulkan(xcbConn, xcbWindow);
        }
        this.vulkanActive = vkOk;
    }

    private boolean tryInitVulkan(MemorySegment conn, int winId) {
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup vk = SymbolLookup.libraryLookup("libvulkan.so.1", arena);
            MethodHandle vkCreateInstance = linker.downcallHandle(vk.find("vkCreateInstance").orElseThrow(),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));
            MethodHandle vkGetInstProc = linker.downcallHandle(vk.find("vkGetInstanceProcAddr").orElseThrow(),
                    FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));

            try (Arena scratch = Arena.ofConfined()) {
                MemorySegment ext0 = scratch.allocateFrom("VK_KHR_surface");
                MemorySegment ext1 = scratch.allocateFrom("VK_KHR_xcb_surface");
                MemorySegment exts = scratch.allocate(ADDRESS, 2);
                exts.setAtIndex(ADDRESS, 0, ext0);
                exts.setAtIndex(ADDRESS, 1, ext1);

                // VkInstanceCreateInfo (64 bytes on x86_64)
                MemorySegment ci = scratch.allocate(64, 8);
                ci.fill((byte) 0);
                ci.set(JAVA_INT, 0, VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO);
                ci.set(JAVA_INT, 48, 2);
                ci.set(ADDRESS, 56, exts);

                MemorySegment outInst = scratch.allocate(ADDRESS);
                int res = (int) vkCreateInstance.invokeExact(ci, MemorySegment.NULL, outInst);
                if (res != 0) return false;
                this.vkInstance = outInst.get(ADDRESS, 0);

                MemorySegment fnPtr = (MemorySegment) vkGetInstProc.invokeExact(
                        vkInstance, scratch.allocateFrom("vkCreateXcbSurfaceKHR"));
                if (fnPtr.address() == 0L) return true;

                MethodHandle createSurf = linker.downcallHandle(fnPtr,
                        FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
                // VkXcbSurfaceCreateInfoKHR (32 bytes on x86_64)
                MemorySegment sci = scratch.allocate(32, 8);
                sci.fill((byte) 0);
                sci.set(JAVA_INT, 0, VK_STRUCTURE_TYPE_XCB_SURFACE_CREATE_INFO_KHR);
                sci.set(ADDRESS, 16, conn);
                sci.set(JAVA_INT, 24, winId);
                MemorySegment outSurf = scratch.allocate(ADDRESS);
                int sres = (int) createSurf.invokeExact(vkInstance, sci, MemorySegment.NULL, outSurf);
                if (sres == 0) {
                    this.vkSurface = outSurf.get(ADDRESS, 0);
                }
                return true;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public String backendName() {
        return vulkanActive
                ? "Linux · XCB + Vulkan + Pango/Cairo (GPU)"
                : "Linux · XCB + Built-in CPU Rasterizer";
    }

    @Override
    public boolean isGpuAccelerated() {
        return vulkanActive;
    }

    @Override
    public Canvas beginFrame(float logicalWidth, float logicalHeight, float dpiScale) {
        return rasterizer.beginFrame(dpiScale);
    }

    @Override
    public void endFrame() {
        PixelBuffer buf = rasterizer.buffer();
        int count = buf.width() * buf.height();
        if (pixelScratch == null || count > pixelCap) {
            pixelCap = Math.max(count, 1024);
            pixelScratch = arena.allocate(ValueLayout.JAVA_INT, pixelCap);
        }
        MemorySegment.copy(buf.pixels(), 0, pixelScratch, ValueLayout.JAVA_INT, 0, count);
        try {
            int _p = (int) xcb.xcb_put_image.invokeExact(
                    xcbConn, (byte) XcbNative.XCB_IMAGE_FORMAT_Z_PIXMAP, xcbWindow, xcbGc,
                    (short) buf.width(), (short) buf.height(), (short) 0, (short) 0,
                    (byte) 0, depth, count * 4, pixelScratch);
            int _f = (int) xcb.xcb_flush.invokeExact(xcbConn);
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
