package io.myjava.platform.win32;

import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.TextShaper;
import io.myjava.platform.Clipboard;
import io.myjava.platform.NativeWindow;
import io.myjava.platform.PlatformBackend;
import io.myjava.platform.WindowConfig;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.ArrayList;
import java.util.List;

/**
 * Windows native platform backend powered exclusively by Java 25 FFM (Win32 + D3D11/Direct2D + DirectWrite + UIA).
 */
public final class Win32PlatformBackend implements PlatformBackend {
    private final boolean forceCpu;
    private final DirectWriteTextShaper directWriteShaper;
    private final TextShaper effectiveShaper;
    private final List<Win32Window> windows = new ArrayList<>();
    private boolean closed = false;

    private final Clipboard clipboard = new Clipboard() {
        @Override public String getText() { return Win32Native.getClipboardText(); }
        @Override public void setText(String text) { Win32Native.setClipboardText(text); }
    };

    public Win32PlatformBackend(boolean forceCpu) {
        this.forceCpu = forceCpu;
        Win32Native.initDpiAndCom();
        DirectWriteTextShaper dw = null;
        if (!forceCpu) {
            try {
                dw = new DirectWriteTextShaper();
            } catch (Throwable t) {
                System.err.println("[MyJava] DirectWrite init failed (" + t.getMessage() + "), using fallback shaper.");
            }
        }
        this.directWriteShaper = dw;
        this.effectiveShaper = (dw != null) ? dw : FallbackTextShaper.INSTANCE;
    }

    @Override
    public String name() {
        return forceCpu
                ? "Windows (Win32 · Built-in CPU Rasterizer)"
                : "Windows (Win32 · Direct3D 11 · DirectWrite · UIA)";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        Win32Window win = new Win32Window(config, directWriteShaper, forceCpu);
        windows.add(win);
        return win;
    }

    @Override
    public TextShaper textShaper() {
        return effectiveShaper;
    }

    @Override
    public Clipboard clipboard() {
        return clipboard;
    }

    /**
     * Demand-driven Win32 message loop: blocks completely inside GetMessageW when idle (0% CPU, 0 GPU frames).
     */
    @Override
    public void runEventLoop() {
        try (Arena msgArena = Arena.ofConfined()) {
            MemorySegment msg = msgArena.allocate(48, 8);
            while (true) {
                int res = (int) Win32Native.GetMessageW.invokeExact(msg, MemorySegment.NULL, 0, 0);
                if (res <= 0) break;
                int _t = (int) Win32Native.TranslateMessage.invokeExact(msg);
                long _d = (long) Win32Native.DispatchMessageW.invokeExact(msg);
            }
        } catch (Throwable t) {
            throw new RuntimeException("Win32 event loop failed", t);
        } finally {
            close();
        }
    }

    @Override
    public void wakeUp() {
        for (Win32Window w : windows) {
            w.requestFrame();
        }
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        for (Win32Window w : windows) {
            w.close();
        }
        windows.clear();
        if (directWriteShaper != null) {
            directWriteShaper.close();
        }
    }
}
