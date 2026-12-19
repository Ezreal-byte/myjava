package io.myjava.platform.linux;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

/**
 * Pure Java 25 FFM bindings to Linux {@code libxcb.so.1} for native window creation,
 * blocking demand-driven event loop ({@code xcb_wait_for_event} -> Idle: zero frames),
 * and pixel presentation via {@code xcb_put_image}.
 */
public final class XcbNative {
    public static final int XCB_COPY_FROM_PARENT = 0;
    public static final int XCB_WINDOW_CLASS_INPUT_OUTPUT = 1;
    public static final int XCB_CW_BACK_PIXEL = 2;
    public static final int XCB_CW_EVENT_MASK = 2048;
    public static final int XCB_IMAGE_FORMAT_Z_PIXMAP = 2;
    public static final int XCB_PROP_MODE_REPLACE = 0;
    public static final int XCB_ATOM_STRING = 31;
    public static final int XCB_ATOM_WM_NAME = 39;

    // Event mask bits
    public static final int XCB_EVENT_MASK_KEY_PRESS = 1;
    public static final int XCB_EVENT_MASK_KEY_RELEASE = 2;
    public static final int XCB_EVENT_MASK_BUTTON_PRESS = 4;
    public static final int XCB_EVENT_MASK_BUTTON_RELEASE = 8;
    public static final int XCB_EVENT_MASK_POINTER_MOTION = 64;
    public static final int XCB_EVENT_MASK_EXPOSURE = 32768;
    public static final int XCB_EVENT_MASK_STRUCTURE_NOTIFY = 131072;

    // Event response types
    public static final int XCB_KEY_PRESS = 2;
    public static final int XCB_KEY_RELEASE = 3;
    public static final int XCB_BUTTON_PRESS = 4;
    public static final int XCB_BUTTON_RELEASE = 5;
    public static final int XCB_MOTION_NOTIFY = 6;
    public static final int XCB_EXPOSE = 12;
    public static final int XCB_CONFIGURE_NOTIFY = 22;

    public final MethodHandle xcb_connect;
    public final MethodHandle xcb_disconnect;
    public final MethodHandle xcb_get_setup;
    public final MethodHandle xcb_setup_roots_iterator;
    public final MethodHandle xcb_generate_id;
    public final MethodHandle xcb_create_window;
    public final MethodHandle xcb_destroy_window;
    public final MethodHandle xcb_map_window;
    public final MethodHandle xcb_flush;
    public final MethodHandle xcb_wait_for_event;
    public final MethodHandle xcb_create_gc;
    public final MethodHandle xcb_put_image;
    public final MethodHandle xcb_change_property;

    public XcbNative(Arena arena) {
        Linker linker = Linker.nativeLinker();
        SymbolLookup xcb = SymbolLookup.libraryLookup("libxcb.so.1", arena);

        this.xcb_connect = dc(linker, xcb, "xcb_connect", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));
        this.xcb_disconnect = dc(linker, xcb, "xcb_disconnect", FunctionDescriptor.ofVoid(ADDRESS));
        this.xcb_get_setup = dc(linker, xcb, "xcb_get_setup", FunctionDescriptor.of(ADDRESS, ADDRESS));
        this.xcb_setup_roots_iterator = dc(linker, xcb, "xcb_setup_roots_iterator",
                FunctionDescriptor.of(java.lang.foreign.MemoryLayout.structLayout(ADDRESS, JAVA_INT, JAVA_INT), ADDRESS));
        this.xcb_generate_id = dc(linker, xcb, "xcb_generate_id", FunctionDescriptor.of(JAVA_INT, ADDRESS));
        this.xcb_create_window = dc(linker, xcb, "xcb_create_window",
                FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_BYTE, JAVA_INT, JAVA_INT,
                        JAVA_SHORT, JAVA_SHORT, JAVA_SHORT, JAVA_SHORT, JAVA_SHORT,
                        JAVA_SHORT, JAVA_INT, JAVA_INT, ADDRESS));
        this.xcb_destroy_window = dc(linker, xcb, "xcb_destroy_window", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
        this.xcb_map_window = dc(linker, xcb, "xcb_map_window", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
        this.xcb_flush = dc(linker, xcb, "xcb_flush", FunctionDescriptor.of(JAVA_INT, ADDRESS));
        this.xcb_wait_for_event = dc(linker, xcb, "xcb_wait_for_event", FunctionDescriptor.of(ADDRESS, ADDRESS));
        this.xcb_create_gc = dc(linker, xcb, "xcb_create_gc",
                FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, ADDRESS));
        this.xcb_put_image = dc(linker, xcb, "xcb_put_image",
                FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_BYTE, JAVA_INT, JAVA_INT,
                        JAVA_SHORT, JAVA_SHORT, JAVA_SHORT, JAVA_SHORT, JAVA_BYTE, JAVA_BYTE, JAVA_INT, ADDRESS));
        this.xcb_change_property = dc(linker, xcb, "xcb_change_property",
                FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_BYTE, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_BYTE, JAVA_INT, ADDRESS));
    }

    private static MethodHandle dc(Linker linker, SymbolLookup lib, String name, FunctionDescriptor desc) {
        return linker.downcallHandle(
                lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError("Missing XCB symbol: " + name)), desc);
    }
}
