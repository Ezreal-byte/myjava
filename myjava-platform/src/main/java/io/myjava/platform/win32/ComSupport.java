package io.myjava.platform.win32;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_CHAR;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

/**
 * Pure Java 25 FFM helpers for calling Windows x64 COM vtable methods with zero JNI.
 */
public final class ComSupport {
    private static final Linker LINKER = Linker.nativeLinker();

    private static final FunctionDescriptor QUERY_INTERFACE_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS);
    private static final FunctionDescriptor RELEASE_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS);

    private ComSupport() {}

    public static boolean isNull(MemorySegment seg) {
        return seg == null || seg.address() == 0L;
    }

    public static MemorySegment vtableFn(MemorySegment comPtr, int index) {
        MemorySegment obj = comPtr.reinterpret(ADDRESS.byteSize());
        MemorySegment vtable = obj.get(ADDRESS, 0).reinterpret((long) (index + 1) * ADDRESS.byteSize());
        return vtable.getAtIndex(ADDRESS, index);
    }

    public static MethodHandle vtableHandle(MemorySegment comPtr, int index, FunctionDescriptor desc) {
        return LINKER.downcallHandle(vtableFn(comPtr, index), desc);
    }

    public static MemorySegment queryInterface(MemorySegment comPtr, MemorySegment iid, Arena scratch) {
        try {
            MemorySegment ppv = scratch.allocate(ADDRESS);
            MethodHandle mh = vtableHandle(comPtr, 0, QUERY_INTERFACE_DESC);
            int hr = (int) mh.invokeExact(comPtr, iid, ppv);
            checkHr(hr, "IUnknown::QueryInterface");
            return ppv.get(ADDRESS, 0);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("QueryInterface failed", t);
        }
    }

    public static int release(MemorySegment comPtr) {
        if (isNull(comPtr)) return 0;
        try {
            MethodHandle mh = vtableHandle(comPtr, 2, RELEASE_DESC);
            return (int) mh.invokeExact(comPtr);
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void checkHr(int hr, String operation) {
        if (hr < 0) {
            throw new IllegalStateException(
                    operation + " failed with HRESULT 0x" + Integer.toHexString(hr).toUpperCase());
        }
    }

    /**
     * Allocates a 16-byte Windows GUID in standard mixed-endian layout.
     */
    public static MemorySegment guid(Arena arena, int d1, int d2, int d3, int... d4) {
        if (d4.length != 8) {
            throw new IllegalArgumentException("GUID d4 must have 8 bytes");
        }
        MemorySegment seg = arena.allocate(16, 4);
        seg.set(JAVA_INT, 0, d1);
        seg.set(JAVA_SHORT, 4, (short) d2);
        seg.set(JAVA_SHORT, 6, (short) d3);
        for (int i = 0; i < 8; i++) {
            seg.set(ValueLayout.JAVA_BYTE, 8 + i, (byte) d4[i]);
        }
        return seg;
    }

    /**
     * Allocates a null-terminated UTF-16LE wide string (WCHAR*).
     */
    public static MemorySegment utf16(Arena arena, String str) {
        String s = str == null ? "" : str;
        MemorySegment seg = arena.allocate(JAVA_CHAR, s.length() + 1L);
        for (int i = 0; i < s.length(); i++) {
            seg.setAtIndex(JAVA_CHAR, i, s.charAt(i));
        }
        seg.setAtIndex(JAVA_CHAR, s.length(), '\0');
        return seg;
    }

    public static String readUtf16(MemorySegment ptr, int maxChars) {
        if (isNull(ptr)) return "";
        MemorySegment mem = ptr.reinterpret((long) maxChars * 2L);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxChars; i++) {
            char c = mem.getAtIndex(JAVA_CHAR, i);
            if (c == '\0') break;
            sb.append(c);
        }
        return sb.toString();
    }
}
