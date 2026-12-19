package io.myjava.platform.win32;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.platform.GraphicsSurface;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Pure Java 25 FFM Direct3D 11 + DXGI Flip-Model SwapChain + Direct2D 1.1 GPU graphics surface.
 */
public final class D3D11GpuSurface implements GraphicsSurface {
    private static final int D3D_DRIVER_TYPE_HARDWARE = 1;
    private static final int D3D_DRIVER_TYPE_WARP = 5;
    private static final int D3D11_CREATE_DEVICE_BGRA_SUPPORT = 0x20;
    private static final int D3D11_SDK_VERSION = 7;

    private static final int DXGI_FORMAT_B8G8R8A8_UNORM = 87;
    private static final int DXGI_USAGE_RENDER_TARGET_OUTPUT = 0x20;
    private static final int DXGI_SWAP_EFFECT_FLIP_DISCARD = 4;
    private static final int DXGI_SWAP_EFFECT_FLIP_SEQUENTIAL = 3;
    private static final int DXGI_ALPHA_MODE_IGNORE = 3;

    private static final int D2D1_ALPHA_MODE_IGNORE = 3;
    private static final int D2D1_BITMAP_OPTIONS_TARGET = 1;
    private static final int D2D1_BITMAP_OPTIONS_CANNOT_DRAW = 2;

    // COM vtable indices
    private static final int VT_DXGI_OBJECT_GET_PARENT = 6;
    private static final int VT_DXGI_DEVICE_GET_ADAPTER = 7;
    private static final int VT_DXGI_FACTORY2_CREATE_SWAPCHAIN_HWND = 15;
    private static final int VT_SWAPCHAIN_PRESENT = 8;
    private static final int VT_SWAPCHAIN_GET_BUFFER = 9;
    private static final int VT_SWAPCHAIN_RESIZE_BUFFERS = 13;

    private static final int VT_D2D_DEVICE_CREATE_CONTEXT = 4;
    private static final int VT_D2D_RT_CREATE_SOLID_BRUSH = 8;
    private static final int VT_D2D_RT_SET_TEXT_AA = 34;
    private static final int VT_D2D_RT_BEGIN_DRAW = 48;
    private static final int VT_D2D_RT_END_DRAW = 49;
    private static final int VT_D2D_RT_SET_DPI = 51;
    private static final int VT_D2D_DC_CREATE_BITMAP_DXGI = 62;
    private static final int VT_D2D_DC_SET_TARGET = 74;

    private static final int D2D1_TEXT_ANTIALIAS_MODE_CLEARTYPE = 1;
    private static final int D2D1_TEXT_ANTIALIAS_MODE_GRAYSCALE = 2;

    private final Arena arena = Arena.ofConfined();
    private final MemorySegment d3dDevice;
    private final MemorySegment d3dContext;
    private final MemorySegment dxgiDevice;
    private final MemorySegment swapChain;
    private final MemorySegment d2dDevice;
    private final MemorySegment d2dContext;
    private final MemorySegment solidBrush;
    private MemorySegment targetBitmap = MemorySegment.NULL;

    private final D2DCanvas canvas;
    private final boolean hardwareAccelerated;
    private float currentDpiScale = 1.0f;
    private boolean closed = false;

    private final MethodHandle mhBeginDraw;
    private final MethodHandle mhEndDraw;
    private final MethodHandle mhSetDpi;
    private final MethodHandle mhSetTarget;
    private final MethodHandle mhPresent;
    private final MethodHandle mhGetBuffer;
    private final MethodHandle mhResizeBuffers;
    private final MethodHandle mhCreateBitmapFromDxgi;

    public D3D11GpuSurface(MemorySegment hwnd, int widthPx, int heightPx, float dpiScale, DirectWriteTextShaper textShaper) {
        this.currentDpiScale = dpiScale;
        Linker linker = Linker.nativeLinker();
        SymbolLookup d3d11Lib = SymbolLookup.libraryLookup("d3d11.dll", arena);
        SymbolLookup d2d1Lib = SymbolLookup.libraryLookup("d2d1.dll", arena);

        MethodHandle d3d11CreateDevice = linker.downcallHandle(
                d3d11Lib.find("D3D11CreateDevice").orElseThrow(),
                FunctionDescriptor.of(JAVA_INT,
                        ADDRESS, JAVA_INT, ADDRESS, JAVA_INT,
                        ADDRESS, JAVA_INT, JAVA_INT,
                        ADDRESS, ADDRESS, ADDRESS));
        MethodHandle d2d1CreateDevice = linker.downcallHandle(
                d2d1Lib.find("D2D1CreateDevice").orElseThrow(),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));

        try {
            MemorySegment outD3dDev = arena.allocate(ADDRESS);
            MemorySegment outFeat = arena.allocate(JAVA_INT);
            MemorySegment outD3dCtx = arena.allocate(ADDRESS);

            int hr = (int) d3d11CreateDevice.invokeExact(
                    MemorySegment.NULL, D3D_DRIVER_TYPE_HARDWARE, MemorySegment.NULL,
                    D3D11_CREATE_DEVICE_BGRA_SUPPORT,
                    MemorySegment.NULL, 0, D3D11_SDK_VERSION,
                    outD3dDev, outFeat, outD3dCtx);
            boolean hw = true;
            if (hr < 0) {
                hw = false;
                hr = (int) d3d11CreateDevice.invokeExact(
                        MemorySegment.NULL, D3D_DRIVER_TYPE_WARP, MemorySegment.NULL,
                        D3D11_CREATE_DEVICE_BGRA_SUPPORT,
                        MemorySegment.NULL, 0, D3D11_SDK_VERSION,
                        outD3dDev, outFeat, outD3dCtx);
                ComSupport.checkHr(hr, "D3D11CreateDevice (WARP)");
            }
            this.hardwareAccelerated = hw;
            this.d3dDevice = outD3dDev.get(ADDRESS, 0);
            this.d3dContext = outD3dCtx.get(ADDRESS, 0);

            // Query IDXGIDevice: {54ec77fa-1377-44e6-8c32-88fd5f44c84c}
            MemorySegment iidDxgiDevice = ComSupport.guid(arena,
                    0x54ec77fa, 0x1377, 0x44e6, 0x8c, 0x32, 0x88, 0xfd, 0x5f, 0x44, 0xc8, 0x4c);
            this.dxgiDevice = ComSupport.queryInterface(d3dDevice, iidDxgiDevice, arena);

            // Get IDXGIAdapter -> IDXGIFactory2
            MemorySegment outAdapter = arena.allocate(ADDRESS);
            hr = (int) ComSupport.vtableHandle(dxgiDevice, VT_DXGI_DEVICE_GET_ADAPTER,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)).invokeExact(dxgiDevice, outAdapter);
            ComSupport.checkHr(hr, "IDXGIDevice::GetAdapter");
            MemorySegment adapter = outAdapter.get(ADDRESS, 0);

            MemorySegment outFactory = arena.allocate(ADDRESS);
            MemorySegment iidFactory2 = ComSupport.guid(arena,
                    0x50c83a1c, 0xe072, 0x4c48, 0x87, 0xb0, 0x36, 0x30, 0xfa, 0x36, 0xa6, 0xd0);
            try {
                hr = (int) ComSupport.vtableHandle(adapter, VT_DXGI_OBJECT_GET_PARENT,
                        FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS))
                        .invokeExact(adapter, iidFactory2, outFactory);
                ComSupport.checkHr(hr, "IDXGIAdapter::GetParent(IDXGIFactory2)");
            } finally {
                ComSupport.release(adapter);
            }
            MemorySegment dxgiFactory = outFactory.get(ADDRESS, 0);

            // CreateSwapChainForHwnd
            MemorySegment desc = arena.allocate(48, 4);
            desc.set(JAVA_INT, 0, Math.max(1, widthPx));
            desc.set(JAVA_INT, 4, Math.max(1, heightPx));
            desc.set(JAVA_INT, 8, DXGI_FORMAT_B8G8R8A8_UNORM);
            desc.set(JAVA_INT, 12, 0); // Stereo = FALSE
            desc.set(JAVA_INT, 16, 1); // SampleDesc.Count
            desc.set(JAVA_INT, 20, 0); // SampleDesc.Quality
            desc.set(JAVA_INT, 24, DXGI_USAGE_RENDER_TARGET_OUTPUT);
            desc.set(JAVA_INT, 28, 2); // BufferCount
            desc.set(JAVA_INT, 32, 0); // DXGI_SCALING_STRETCH
            desc.set(JAVA_INT, 36, DXGI_SWAP_EFFECT_FLIP_DISCARD);
            desc.set(JAVA_INT, 40, DXGI_ALPHA_MODE_IGNORE);
            desc.set(JAVA_INT, 44, 0);

            MemorySegment outSwap = arena.allocate(ADDRESS);
            try {
                MethodHandle createSwap = ComSupport.vtableHandle(dxgiFactory, VT_DXGI_FACTORY2_CREATE_SWAPCHAIN_HWND,
                        FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
                hr = (int) createSwap.invokeExact(dxgiFactory, d3dDevice, hwnd, desc,
                        MemorySegment.NULL, MemorySegment.NULL, outSwap);
                if (hr < 0) {
                    // Fallback to FLIP_SEQUENTIAL for older drivers
                    desc.set(JAVA_INT, 36, DXGI_SWAP_EFFECT_FLIP_SEQUENTIAL);
                    hr = (int) createSwap.invokeExact(dxgiFactory, d3dDevice, hwnd, desc,
                            MemorySegment.NULL, MemorySegment.NULL, outSwap);
                }
                ComSupport.checkHr(hr, "IDXGIFactory2::CreateSwapChainForHwnd");
            } finally {
                ComSupport.release(dxgiFactory);
            }
            this.swapChain = outSwap.get(ADDRESS, 0);

            // Create D2D1 Device & DeviceContext
            MemorySegment outD2dDev = arena.allocate(ADDRESS);
            hr = (int) d2d1CreateDevice.invokeExact(dxgiDevice, MemorySegment.NULL, outD2dDev);
            ComSupport.checkHr(hr, "D2D1CreateDevice");
            this.d2dDevice = outD2dDev.get(ADDRESS, 0);

            MemorySegment outD2dCtx = arena.allocate(ADDRESS);
            hr = (int) ComSupport.vtableHandle(d2dDevice, VT_D2D_DEVICE_CREATE_CONTEXT,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS))
                    .invokeExact(d2dDevice, 0, outD2dCtx);
            ComSupport.checkHr(hr, "ID2D1Device::CreateDeviceContext");
            this.d2dContext = outD2dCtx.get(ADDRESS, 0);

            // Use Grayscale AA at HiDPI (>= 120% scale) like WinUI 3 / Edge to avoid CJK stroke
            // over-thickening and RGB fringing on colored buttons; keep ClearType on 1x (96 DPI) displays.
            int textAaMode = dpiScale >= 1.2f
                    ? D2D1_TEXT_ANTIALIAS_MODE_GRAYSCALE
                    : D2D1_TEXT_ANTIALIAS_MODE_CLEARTYPE;
            ComSupport.vtableHandle(d2dContext, VT_D2D_RT_SET_TEXT_AA,
                    FunctionDescriptor.ofVoid(ADDRESS, JAVA_INT))
                    .invokeExact(d2dContext, textAaMode);

            // Create reusable SolidColorBrush
            MemorySegment initColor = arena.allocate(16, 4);
            initColor.set(JAVA_FLOAT, 12, 1f);
            MemorySegment outBrush = arena.allocate(ADDRESS);
            hr = (int) ComSupport.vtableHandle(d2dContext, VT_D2D_RT_CREATE_SOLID_BRUSH,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS))
                    .invokeExact(d2dContext, initColor, MemorySegment.NULL, outBrush);
            ComSupport.checkHr(hr, "ID2D1RenderTarget::CreateSolidColorBrush");
            this.solidBrush = outBrush.get(ADDRESS, 0);

            this.mhBeginDraw = ComSupport.vtableHandle(d2dContext, VT_D2D_RT_BEGIN_DRAW,
                    FunctionDescriptor.ofVoid(ADDRESS));
            this.mhEndDraw = ComSupport.vtableHandle(d2dContext, VT_D2D_RT_END_DRAW,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));
            this.mhSetDpi = ComSupport.vtableHandle(d2dContext, VT_D2D_RT_SET_DPI,
                    FunctionDescriptor.ofVoid(ADDRESS, JAVA_FLOAT, JAVA_FLOAT));
            this.mhSetTarget = ComSupport.vtableHandle(d2dContext, VT_D2D_DC_SET_TARGET,
                    FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
            this.mhCreateBitmapFromDxgi = ComSupport.vtableHandle(d2dContext, VT_D2D_DC_CREATE_BITMAP_DXGI,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
            this.mhPresent = ComSupport.vtableHandle(swapChain, VT_SWAPCHAIN_PRESENT,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT));
            this.mhGetBuffer = ComSupport.vtableHandle(swapChain, VT_SWAPCHAIN_GET_BUFFER,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, ADDRESS));
            this.mhResizeBuffers = ComSupport.vtableHandle(swapChain, VT_SWAPCHAIN_RESIZE_BUFFERS,
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT));

            bindBackbufferTarget(dpiScale);
            this.canvas = new D2DCanvas(d2dContext, solidBrush, textShaper, arena);
        } catch (RuntimeException e) {
            close();
            throw e;
        } catch (Throwable t) {
            close();
            throw new RuntimeException("Failed to initialize D3D11/Direct2D GPU surface", t);
        }
    }

    private void bindBackbufferTarget(float dpiScale) throws Throwable {
        try (Arena scratch = Arena.ofConfined()) {
            // IID_IDXGISurface = {cafcb56c-6ac3-4889-bf47-9e23bbd260ec}
            MemorySegment iidSurface = ComSupport.guid(scratch,
                    0xcafcb56c, 0x6ac3, 0x4889, 0xbf, 0x47, 0x9e, 0x23, 0xbb, 0xd2, 0x60, 0xec);
            MemorySegment outSurface = scratch.allocate(ADDRESS);
            int hr = (int) mhGetBuffer.invokeExact(swapChain, 0, iidSurface, outSurface);
            ComSupport.checkHr(hr, "IDXGISwapChain::GetBuffer");
            MemorySegment dxgiSurface = outSurface.get(ADDRESS, 0);

            try {
                // D2D1_BITMAP_PROPERTIES1 (32 bytes on x64)
                MemorySegment props = scratch.allocate(32, 8);
                props.set(JAVA_INT, 0, DXGI_FORMAT_B8G8R8A8_UNORM);
                props.set(JAVA_INT, 4, D2D1_ALPHA_MODE_IGNORE);
                float dpi = 96f * Math.max(0.5f, dpiScale);
                props.set(JAVA_FLOAT, 8, dpi);
                props.set(JAVA_FLOAT, 12, dpi);
                props.set(JAVA_INT, 16, D2D1_BITMAP_OPTIONS_TARGET | D2D1_BITMAP_OPTIONS_CANNOT_DRAW);
                props.set(ADDRESS, 24, MemorySegment.NULL);

                MemorySegment outBitmap = scratch.allocate(ADDRESS);
                hr = (int) mhCreateBitmapFromDxgi.invokeExact(d2dContext, dxgiSurface, props, outBitmap);
                ComSupport.checkHr(hr, "ID2D1DeviceContext::CreateBitmapFromDxgiSurface");
                this.targetBitmap = outBitmap.get(ADDRESS, 0);
                mhSetTarget.invokeExact(d2dContext, targetBitmap);
                mhSetDpi.invokeExact(d2dContext, dpi, dpi);
            } finally {
                ComSupport.release(dxgiSurface);
            }
        }
    }

    @Override
    public String backendName() {
        return hardwareAccelerated
                ? "Win32 · Direct3D 11 + Direct2D + DirectWrite (GPU)"
                : "Win32 · Direct3D 11 WARP + DirectWrite";
    }

    @Override
    public boolean isGpuAccelerated() {
        return hardwareAccelerated;
    }

    @Override
    public Canvas beginFrame(float logicalWidth, float logicalHeight, float dpiScale) {
        if (Math.abs(dpiScale - currentDpiScale) > 0.001f) {
            currentDpiScale = dpiScale;
            float dpi = 96f * Math.max(0.5f, dpiScale);
            try {
                mhSetDpi.invokeExact(d2dContext, dpi, dpi);
            } catch (Throwable ignored) {}
        }
        try {
            mhBeginDraw.invokeExact(d2dContext);
            canvas.resetFrameState();
        } catch (Throwable t) {
            throw new RuntimeException("BeginDraw failed", t);
        }
        return canvas;
    }

    @Override
    public void endFrame() {
        try {
            int hr = (int) mhEndDraw.invokeExact(d2dContext, MemorySegment.NULL, MemorySegment.NULL);
            if (hr >= 0) {
                int _p = (int) mhPresent.invokeExact(swapChain, 1, 0);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void resize(int pixelWidth, int pixelHeight) {
        if (closed || pixelWidth <= 0 || pixelHeight <= 0) return;
        try {
            mhSetTarget.invokeExact(d2dContext, MemorySegment.NULL);
            if (!ComSupport.isNull(targetBitmap)) {
                ComSupport.release(targetBitmap);
                targetBitmap = MemorySegment.NULL;
            }
            int hr = (int) mhResizeBuffers.invokeExact(swapChain, 0, pixelWidth, pixelHeight, 0, 0);
            if (hr >= 0) {
                bindBackbufferTarget(currentDpiScale);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        if (!ComSupport.isNull(d2dContext) && mhSetTarget != null) {
            try { mhSetTarget.invokeExact(d2dContext, MemorySegment.NULL); } catch (Throwable ignored) {}
        }
        ComSupport.release(targetBitmap);
        ComSupport.release(solidBrush);
        ComSupport.release(d2dContext);
        ComSupport.release(d2dDevice);
        ComSupport.release(swapChain);
        ComSupport.release(dxgiDevice);
        ComSupport.release(d3dContext);
        ComSupport.release(d3dDevice);
        arena.close();
    }

    /**
     * Lightweight non-window smoke check verifying D3D11 + Direct2D device creation succeeds on this machine.
     */
    public static boolean probeDeviceAvailable() {
        try (Arena probeArena = Arena.ofConfined()) {
            Linker linker = Linker.nativeLinker();
            SymbolLookup d3d11Lib = SymbolLookup.libraryLookup("d3d11.dll", probeArena);
            SymbolLookup d2d1Lib = SymbolLookup.libraryLookup("d2d1.dll", probeArena);
            MethodHandle createDev = linker.downcallHandle(
                    d3d11Lib.find("D3D11CreateDevice").orElseThrow(),
                    FunctionDescriptor.of(JAVA_INT,
                            ADDRESS, JAVA_INT, ADDRESS, JAVA_INT,
                            ADDRESS, JAVA_INT, JAVA_INT,
                            ADDRESS, ADDRESS, ADDRESS));
            MethodHandle createD2d = linker.downcallHandle(
                    d2d1Lib.find("D2D1CreateDevice").orElseThrow(),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));

            MemorySegment outDev = probeArena.allocate(ADDRESS);
            MemorySegment outFeat = probeArena.allocate(JAVA_INT);
            MemorySegment outCtx = probeArena.allocate(ADDRESS);
            int hr = (int) createDev.invokeExact(
                    MemorySegment.NULL, D3D_DRIVER_TYPE_HARDWARE, MemorySegment.NULL,
                    D3D11_CREATE_DEVICE_BGRA_SUPPORT,
                    MemorySegment.NULL, 0, D3D11_SDK_VERSION,
                    outDev, outFeat, outCtx);
            if (hr < 0) {
                hr = (int) createDev.invokeExact(
                        MemorySegment.NULL, D3D_DRIVER_TYPE_WARP, MemorySegment.NULL,
                        D3D11_CREATE_DEVICE_BGRA_SUPPORT,
                        MemorySegment.NULL, 0, D3D11_SDK_VERSION,
                        outDev, outFeat, outCtx);
            }
            if (hr < 0) return false;
            MemorySegment dev = outDev.get(ADDRESS, 0);
            MemorySegment ctx = outCtx.get(ADDRESS, 0);
            MemorySegment dxgi = MemorySegment.NULL;
            MemorySegment d2d = MemorySegment.NULL;
            try {
                MemorySegment iidDxgi = ComSupport.guid(probeArena,
                        0x54ec77fa, 0x1377, 0x44e6, 0x8c, 0x32, 0x88, 0xfd, 0x5f, 0x44, 0xc8, 0x4c);
                dxgi = ComSupport.queryInterface(dev, iidDxgi, probeArena);
                MemorySegment outD2d = probeArena.allocate(ADDRESS);
                hr = (int) createD2d.invokeExact(dxgi, MemorySegment.NULL, outD2d);
                if (hr < 0) return false;
                d2d = outD2d.get(ADDRESS, 0);
                return !ComSupport.isNull(d2d);
            } finally {
                ComSupport.release(d2d);
                ComSupport.release(dxgi);
                ComSupport.release(ctx);
                ComSupport.release(dev);
            }
        } catch (Throwable t) {
            return false;
        }
    }
}
