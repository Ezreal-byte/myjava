package io.myjava.platform.macos;

import io.myjava.a11y.A11yBridge;
import io.myjava.a11y.A11yTree;
import io.myjava.a11y.A11yTreeDiff;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

/**
 * macOS NSAccessibility bridge posting native focus/value notifications via AppKit FFM.
 */
public final class MacOsA11yBridge implements A11yBridge {
    private final ObjCRuntime objc;
    private final MemorySegment nsWindow;
    private final Arena arena = Arena.ofShared();
    private final MethodHandle mhPostNotification;

    public MacOsA11yBridge(ObjCRuntime objc, MemorySegment nsWindow) {
        this.objc = objc;
        this.nsWindow = nsWindow;
        MethodHandle post = null;
        try {
            SymbolLookup appKit = SymbolLookup.libraryLookup(
                    "/System/Library/Frameworks/AppKit.framework/AppKit", arena);
            post = appKit.find("NSAccessibilityPostNotification")
                    .map(s -> Linker.nativeLinker().downcallHandle(s, FunctionDescriptor.ofVoid(ADDRESS, ADDRESS)))
                    .orElse(null);
        } catch (Throwable ignored) {}
        this.mhPostNotification = post;
    }

    @Override
    public void updateTree(A11yTree tree, A11yTreeDiff diff) {
        if (mhPostNotification == null || diff == null || !diff.focusChanged()) return;
        try {
            MemorySegment notif = objc.nsString("NSAccessibilityFocusedUIElementChanged");
            mhPostNotification.invokeExact(nsWindow, notif);
        } catch (Throwable ignored) {}
    }

    @Override
    public void close() {
        arena.close();
    }
}
