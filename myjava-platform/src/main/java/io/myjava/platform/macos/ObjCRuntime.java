package io.myjava.platform.macos;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Pure Java 25 FFM Objective-C Runtime bridge (libobjc.A.dylib) for Cocoa, Metal, and NSAccessibility.
 */
public final class ObjCRuntime {
    public static final StructLayout CG_POINT = MemoryLayout.structLayout(
            JAVA_DOUBLE.withName("x"), JAVA_DOUBLE.withName("y"));
    public static final StructLayout CG_SIZE = MemoryLayout.structLayout(
            JAVA_DOUBLE.withName("width"), JAVA_DOUBLE.withName("height"));
    public static final StructLayout NS_RECT = MemoryLayout.structLayout(
            CG_POINT.withName("origin"), CG_SIZE.withName("size"));

    private final Arena arena;
    private final MethodHandle mhGetClass;
    private final MethodHandle mhSelRegister;
    private final MethodHandle mhMsgPtr0;
    private final MethodHandle mhMsgPtr1;
    private final MethodHandle mhMsgPtr2;
    private final MethodHandle mhMsgVoid0;
    private final MethodHandle mhMsgVoid1;
    private final MethodHandle mhMsgVoidLong;
    private final MethodHandle mhMsgVoidBool;
    private final MethodHandle mhMsgLong0;
    private final MethodHandle mhMsgDouble0;
    private final MethodHandle mhMsgInitWindow;

    public ObjCRuntime(Arena arena) {
        this.arena = arena;
        Linker linker = Linker.nativeLinker();
        SymbolLookup objc = SymbolLookup.libraryLookup("/usr/lib/libobjc.A.dylib", arena);
        MemorySegment msgSendSym = objc.find("objc_msgSend").orElseThrow();

        this.mhGetClass = linker.downcallHandle(objc.find("objc_getClass").orElseThrow(),
                FunctionDescriptor.of(ADDRESS, ADDRESS));
        this.mhSelRegister = linker.downcallHandle(objc.find("sel_registerName").orElseThrow(),
                FunctionDescriptor.of(ADDRESS, ADDRESS));
        this.mhMsgPtr0 = linker.downcallHandle(msgSendSym, FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));
        this.mhMsgPtr1 = linker.downcallHandle(msgSendSym, FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS));
        this.mhMsgPtr2 = linker.downcallHandle(msgSendSym, FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
        this.mhMsgVoid0 = linker.downcallHandle(msgSendSym, FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
        this.mhMsgVoid1 = linker.downcallHandle(msgSendSym, FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS));
        this.mhMsgVoidLong = linker.downcallHandle(msgSendSym, FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, JAVA_LONG));
        this.mhMsgVoidBool = linker.downcallHandle(msgSendSym, FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, JAVA_BOOLEAN));
        this.mhMsgLong0 = linker.downcallHandle(msgSendSym, FunctionDescriptor.of(JAVA_LONG, ADDRESS, ADDRESS));
        this.mhMsgDouble0 = linker.downcallHandle(msgSendSym, FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS, ADDRESS));
        this.mhMsgInitWindow = linker.downcallHandle(msgSendSym,
                FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, NS_RECT, JAVA_LONG, JAVA_LONG, JAVA_BOOLEAN));
    }

    public MemorySegment cls(String name) {
        try (Arena scratch = Arena.ofConfined()) {
            return (MemorySegment) mhGetClass.invokeExact(scratch.allocateFrom(name));
        } catch (Throwable t) {
            throw new RuntimeException("objc_getClass failed for " + name, t);
        }
    }

    public MemorySegment sel(String name) {
        try (Arena scratch = Arena.ofConfined()) {
            return (MemorySegment) mhSelRegister.invokeExact(scratch.allocateFrom(name));
        } catch (Throwable t) {
            throw new RuntimeException("sel_registerName failed for " + name, t);
        }
    }

    public MemorySegment msgPtr(MemorySegment target, String selector) {
        try { return (MemorySegment) mhMsgPtr0.invokeExact(target, sel(selector)); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public MemorySegment msgPtr(MemorySegment target, String selector, MemorySegment arg1) {
        try { return (MemorySegment) mhMsgPtr1.invokeExact(target, sel(selector), arg1); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public MemorySegment msgPtr(MemorySegment target, String selector, MemorySegment arg1, MemorySegment arg2) {
        try { return (MemorySegment) mhMsgPtr2.invokeExact(target, sel(selector), arg1, arg2); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public void msgVoid(MemorySegment target, String selector) {
        try { mhMsgVoid0.invokeExact(target, sel(selector)); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public void msgVoid(MemorySegment target, String selector, MemorySegment arg1) {
        try { mhMsgVoid1.invokeExact(target, sel(selector), arg1); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public void msgVoidLong(MemorySegment target, String selector, long arg) {
        try { mhMsgVoidLong.invokeExact(target, sel(selector), arg); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public void msgVoidBool(MemorySegment target, String selector, boolean arg) {
        try { mhMsgVoidBool.invokeExact(target, sel(selector), arg); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public long msgLong(MemorySegment target, String selector) {
        try { return (long) mhMsgLong0.invokeExact(target, sel(selector)); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public double msgDouble(MemorySegment target, String selector) {
        try { return (double) mhMsgDouble0.invokeExact(target, sel(selector)); }
        catch (Throwable t) { throw new RuntimeException(t); }
    }

    public MemorySegment nsString(String javaStr) {
        try (Arena scratch = Arena.ofConfined()) {
            return msgPtr(cls("NSString"), "stringWithUTF8String:", scratch.allocateFrom(javaStr == null ? "" : javaStr));
        }
    }

    public MemorySegment initNSWindow(MemorySegment allocated, double x, double y, double w, double h, long styleMask) {
        try (Arena scratch = Arena.ofConfined()) {
            MemorySegment rect = scratch.allocate(NS_RECT);
            rect.set(JAVA_DOUBLE, 0, x);
            rect.set(JAVA_DOUBLE, 8, y);
            rect.set(JAVA_DOUBLE, 16, w);
            rect.set(JAVA_DOUBLE, 24, h);
            return (MemorySegment) mhMsgInitWindow.invokeExact(
                    allocated, sel("initWithContentRect:styleMask:backing:defer:"),
                    rect, styleMask, 2L /* NSBackingStoreBuffered */, false);
        } catch (Throwable t) {
            throw new RuntimeException("NSWindow init failed", t);
        }
    }
}
