package io.myjava.platform.win32;

import io.myjava.a11y.A11yBridge;
import io.myjava.a11y.A11yTree;
import io.myjava.a11y.A11yTreeDiff;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.atomic.AtomicInteger;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Windows UI Automation (uiautomationcore.dll) accessibility bridge via pure Java 25 FFM COM upcalls.
 * Responds to Win32 WM_GETOBJECT (UiaRootObjectId = -25) with a live IRawElementProviderSimple COM object.
 */
public final class Win32UiaBridge implements A11yBridge {
    public static final long UIA_ROOT_OBJECT_ID = -25L;
    private static final int PROVIDER_OPTIONS_SERVER_SIDE = 0x2;
    private static final int S_OK = 0;
    private static final int E_NOINTERFACE = 0x80004002;
    private static final int UIA_FOCUS_CHANGED_EVENT_ID = 20005;

    private final MemorySegment hwnd;
    private final Arena arena = Arena.ofShared();
    private final MethodHandle mhUiaReturnProvider;
    private final MethodHandle mhUiaHostProviderFromHwnd;
    private final MethodHandle mhUiaRaiseEvent;
    private final MemorySegment comProviderObject;
    private final AtomicInteger refCount = new AtomicInteger(1);
    private volatile A11yTree latestTree = A11yTree.EMPTY;

    public Win32UiaBridge(MemorySegment hwnd) {
        this.hwnd = hwnd;
        Linker linker = Linker.nativeLinker();
        MethodHandle retProv = null;
        MethodHandle hostProv = null;
        MethodHandle raiseEvt = null;
        try {
            SymbolLookup uia = SymbolLookup.libraryLookup("uiautomationcore.dll", arena);
            retProv = uia.find("UiaReturnRawElementProvider")
                    .map(s -> linker.downcallHandle(s,
                            FunctionDescriptor.of(JAVA_LONG, ADDRESS, JAVA_LONG, JAVA_LONG, ADDRESS)))
                    .orElse(null);
            hostProv = uia.find("UiaHostProviderFromHwnd")
                    .map(s -> linker.downcallHandle(s,
                            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)))
                    .orElse(null);
            raiseEvt = uia.find("UiaRaiseAutomationEvent")
                    .map(s -> linker.downcallHandle(s,
                            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT)))
                    .orElse(null);
        } catch (Throwable ignored) {}
        this.mhUiaReturnProvider = retProv;
        this.mhUiaHostProviderFromHwnd = hostProv;
        this.mhUiaRaiseEvent = raiseEvt;
        this.comProviderObject = buildComProvider(linker);
    }

    private MemorySegment buildComProvider(Linker linker) {
        try {
            MethodHandles.Lookup lk = MethodHandles.lookup();
            // IRawElementProviderSimple vtable (7 slots):
            // 0: QueryInterface(this, riid, ppv)
            // 1: AddRef(this)
            // 2: Release(this)
            // 3: get_ProviderOptions(this, ProviderOptions* pRetVal)
            // 4: GetPatternProvider(this, PATTERNID patternId, IUnknown** pRetVal)
            // 5: GetPropertyValue(this, PROPERTYID propertyId, VARIANT* pRetVal)
            // 6: get_HostRawElementProvider(this, IRawElementProviderSimple** pRetVal)
            MemorySegment fnQi = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comQueryInterface",
                            MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS), arena);
            MemorySegment fnAddRef = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comAddRef",
                            MethodType.methodType(int.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS), arena);
            MemorySegment fnRelease = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comRelease",
                            MethodType.methodType(int.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS), arena);
            MemorySegment fnOpts = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comGetProviderOptions",
                            MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS), arena);
            MemorySegment fnPat = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comGetPatternProvider",
                            MethodType.methodType(int.class, MemorySegment.class, int.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS), arena);
            MemorySegment fnProp = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comGetPropertyValue",
                            MethodType.methodType(int.class, MemorySegment.class, int.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS), arena);
            MemorySegment fnHost = linker.upcallStub(
                    lk.findVirtual(Win32UiaBridge.class, "comGetHostProvider",
                            MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class)).bindTo(this),
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS), arena);

            MemorySegment vtable = arena.allocate(ADDRESS, 7);
            vtable.setAtIndex(ADDRESS, 0, fnQi);
            vtable.setAtIndex(ADDRESS, 1, fnAddRef);
            vtable.setAtIndex(ADDRESS, 2, fnRelease);
            vtable.setAtIndex(ADDRESS, 3, fnOpts);
            vtable.setAtIndex(ADDRESS, 4, fnPat);
            vtable.setAtIndex(ADDRESS, 5, fnProp);
            vtable.setAtIndex(ADDRESS, 6, fnHost);

            MemorySegment obj = arena.allocate(ADDRESS);
            obj.set(ADDRESS, 0, vtable);
            return obj;
        } catch (Throwable t) {
            return MemorySegment.NULL;
        }
    }

    public long handleWmGetObject(long wParam, long lParam) {
        if (lParam != UIA_ROOT_OBJECT_ID || mhUiaReturnProvider == null || ComSupport.isNull(comProviderObject)) {
            return 0L;
        }
        try {
            return (long) mhUiaReturnProvider.invokeExact(hwnd, wParam, lParam, comProviderObject);
        } catch (Throwable t) {
            return 0L;
        }
    }

    @Override
    public void updateTree(A11yTree tree, A11yTreeDiff diff) {
        this.latestTree = tree;
        if (diff != null && diff.focusChanged() && mhUiaRaiseEvent != null && !ComSupport.isNull(comProviderObject)) {
            try {
                int _r = (int) mhUiaRaiseEvent.invokeExact(comProviderObject, UIA_FOCUS_CHANGED_EVENT_ID);
            } catch (Throwable ignored) {}
        }
    }

    public A11yTree latestTree() {
        return latestTree;
    }

    // COM upcall implementations
    @SuppressWarnings("unused")
    private int comQueryInterface(MemorySegment self, MemorySegment riid, MemorySegment ppv) {
        if (ComSupport.isNull(ppv)) return E_NOINTERFACE;
        MemorySegment out = ppv.reinterpret(ADDRESS.byteSize());
        out.set(ADDRESS, 0, comProviderObject);
        refCount.incrementAndGet();
        return S_OK;
    }

    @SuppressWarnings("unused")
    private int comAddRef(MemorySegment self) {
        return refCount.incrementAndGet();
    }

    @SuppressWarnings("unused")
    private int comRelease(MemorySegment self) {
        return Math.max(1, refCount.decrementAndGet());
    }

    @SuppressWarnings("unused")
    private int comGetProviderOptions(MemorySegment self, MemorySegment pRetVal) {
        if (!ComSupport.isNull(pRetVal)) {
            pRetVal.reinterpret(JAVA_INT.byteSize()).set(JAVA_INT, 0, PROVIDER_OPTIONS_SERVER_SIDE);
        }
        return S_OK;
    }

    @SuppressWarnings("unused")
    private int comGetPatternProvider(MemorySegment self, int patternId, MemorySegment pRetVal) {
        if (!ComSupport.isNull(pRetVal)) {
            pRetVal.reinterpret(ADDRESS.byteSize()).set(ADDRESS, 0, MemorySegment.NULL);
        }
        return S_OK;
    }

    @SuppressWarnings("unused")
    private int comGetPropertyValue(MemorySegment self, int propertyId, MemorySegment pRetVal) {
        if (!ComSupport.isNull(pRetVal)) {
            // Leave VARIANT as VT_EMPTY (0) so UIA uses default host/window properties cleanly
            pRetVal.reinterpret(24).fill((byte) 0);
        }
        return S_OK;
    }

    @SuppressWarnings("unused")
    private int comGetHostProvider(MemorySegment self, MemorySegment pRetVal) {
        if (mhUiaHostProviderFromHwnd == null || ComSupport.isNull(pRetVal)) {
            return S_OK;
        }
        try {
            return (int) mhUiaHostProviderFromHwnd.invokeExact(hwnd, pRetVal);
        } catch (Throwable t) {
            return S_OK;
        }
    }

    @Override
    public void close() {
        arena.close();
    }
}
