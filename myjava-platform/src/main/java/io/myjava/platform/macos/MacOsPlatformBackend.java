package io.myjava.platform.macos;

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
 * Pure Java 25 FFM macOS native platform backend (Cocoa · Metal · CoreText · NSAccessibility).
 */
public final class MacOsPlatformBackend implements PlatformBackend {
    private final Arena arena = Arena.ofShared();
    private final CoreTextShaper shaper = new CoreTextShaper();
    private final List<CocoaWindow> windows = new ArrayList<>();
    private ObjCRuntime objc;
    private MemorySegment nsApp = MemorySegment.NULL;
    private boolean running = false;

    private final Clipboard clipboard = new Clipboard() {
        private String localFallback = "";
        @Override public String getText() { return localFallback; }
        @Override public void setText(String text) { localFallback = text == null ? "" : text; }
    };

    private synchronized ObjCRuntime ensureObjC() {
        if (objc == null) {
            objc = new ObjCRuntime(arena);
            nsApp = objc.msgPtr(objc.cls("NSApplication"), "sharedApplication");
            objc.msgVoidLong(nsApp, "setActivationPolicy:", 0L /* NSApplicationActivationPolicyRegular */);
            objc.msgVoid(nsApp, "finishLaunching");
        }
        return objc;
    }

    @Override
    public String name() {
        return "macOS (Cocoa · Metal · CoreText · NSAccessibility)";
    }

    @Override
    public NativeWindow createWindow(WindowConfig config) {
        CocoaWindow w = new CocoaWindow(ensureObjC(), config);
        windows.add(w);
        return w;
    }

    @Override
    public TextShaper textShaper() {
        return shaper;
    }

    @Override
    public Clipboard clipboard() {
        return clipboard;
    }

    @Override
    public void runEventLoop() {
        ObjCRuntime rt = ensureObjC();
        rt.msgVoidBool(nsApp, "activateIgnoringOtherApps:", true);
        running = true;
        // Demand-driven Cocoa event pump (sleeps on distantFuture when idle)
        MemorySegment distantFuture = rt.msgPtr(rt.cls("NSDate"), "distantFuture");
        MemorySegment defaultMode = rt.nsString("kCFRunLoopDefaultMode");
        while (running && !windows.isEmpty()) {
            for (CocoaWindow w : windows) {
                w.renderIfPending();
            }
            MemorySegment ev = rt.msgPtr(nsApp, "nextEventMatchingMask:untilDate:", distantFuture);
            if (ev.address() != 0L) {
                rt.msgVoid(nsApp, "sendEvent:", ev);
                rt.msgVoid(nsApp, "updateWindows");
            }
            if (defaultMode.address() == 0L) break;
        }
    }

    @Override
    public void wakeUp() {
        for (CocoaWindow w : windows) {
            w.requestFrame();
        }
    }

    @Override
    public void close() {
        running = false;
        for (CocoaWindow w : windows) w.close();
        windows.clear();
        shaper.close();
        arena.close();
    }
}
