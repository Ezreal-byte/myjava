package io.myjava.platform.win32;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

/**
 * Pure Java 25 FFM downcall bindings for core Win32 APIs (user32, kernel32, gdi32, imm32, ole32).
 */
public final class Win32Native {
    // Window Styles
    public static final int WS_OVERLAPPEDWINDOW = 0x00CF0000;
    public static final int WS_VISIBLE = 0x10000000;
    public static final int WS_THICKFRAME = 0x00040000;
    public static final int WS_MAXIMIZEBOX = 0x00010000;
    public static final int CW_USEDEFAULT = 0x80000000;
    public static final int CS_HREDRAW = 0x0002;
    public static final int CS_VREDRAW = 0x0001;
    public static final int CS_DBLCLKS = 0x0008;
    public static final int SW_SHOW = 5;
    public static final int SW_MAXIMIZE = 3;
    public static final int SW_MINIMIZE = 6;
    public static final int SW_RESTORE = 9;

    // Window Messages
    public static final int WM_DESTROY = 0x0002;
    public static final int WM_SIZE = 0x0005;
    public static final int WM_SETFOCUS = 0x0007;
    public static final int WM_KILLFOCUS = 0x0008;
    public static final int WM_PAINT = 0x000F;
    public static final int WM_CLOSE = 0x0010;
    public static final int WM_ERASEBKGND = 0x0014;
    public static final int WM_SETCURSOR = 0x0020;
    public static final int WM_GETMINMAXINFO = 0x0024;
    public static final int WM_GETOBJECT = 0x003D;
    public static final int WM_NCCALCSIZE = 0x0083;
    public static final int WM_NCHITTEST = 0x0084;
    public static final int WM_NCLBUTTONDOWN = 0x00A1;

    // Hit-test constants
    public static final long HTCLIENT = 1L;
    public static final long HTCAPTION = 2L;
    public static final long HTLEFT = 10L;
    public static final long HTRIGHT = 11L;
    public static final long HTTOP = 12L;
    public static final long HTTOPLEFT = 13L;
    public static final long HTTOPRIGHT = 14L;
    public static final long HTBOTTOM = 15L;
    public static final long HTBOTTOMLEFT = 16L;
    public static final long HTBOTTOMRIGHT = 17L;
    public static final int WM_KEYDOWN = 0x0100;
    public static final int WM_KEYUP = 0x0101;
    public static final int WM_CHAR = 0x0102;
    public static final int WM_MOUSEMOVE = 0x0200;
    public static final int WM_LBUTTONDOWN = 0x0201;
    public static final int WM_LBUTTONUP = 0x0202;
    public static final int WM_LBUTTONDBLCLK = 0x0203;
    public static final int WM_RBUTTONDOWN = 0x0204;
    public static final int WM_RBUTTONUP = 0x0205;
    public static final int WM_MBUTTONDOWN = 0x0207;
    public static final int WM_MBUTTONUP = 0x0208;
    public static final int WM_MOUSEWHEEL = 0x020A;
    public static final int WM_DPICHANGED = 0x02E0;
    public static final int WM_APP_WAKE = 0x8001;

    // Cursors
    public static final long IDC_ARROW = 32512L;
    public static final long IDC_IBEAM = 32513L;
    public static final long IDC_SIZEWE = 32644L;
    public static final long IDC_SIZENS = 32645L;
    public static final long IDC_NO = 32648L;
    public static final long IDC_HAND = 32649L;

    // Clipboard / Global Memory
    public static final int CF_UNICODETEXT = 13;
    public static final int GMEM_MOVEABLE = 0x0002;

    // Key State
    public static final int VK_SHIFT = 0x10;
    public static final int VK_CONTROL = 0x11;
    public static final int VK_MENU = 0x12;

    // DPI Awareness
    public static final long DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2 = -4L;

    // GDI
    public static final int DIB_RGB_COLORS = 0;
    public static final int SRCCOPY = 0x00CC0020;

    // COM
    public static final int COINIT_APARTMENTTHREADED = 0x2;

    private static final Linker LINKER = Linker.nativeLinker();
    private static final Arena LIB_ARENA = Arena.ofAuto();

    private static final SymbolLookup USER32 = SymbolLookup.libraryLookup("user32.dll", LIB_ARENA);
    private static final SymbolLookup KERNEL32 = SymbolLookup.libraryLookup("kernel32.dll", LIB_ARENA);
    private static final SymbolLookup GDI32 = SymbolLookup.libraryLookup("gdi32.dll", LIB_ARENA);
    private static final SymbolLookup OLE32 = SymbolLookup.libraryLookup("ole32.dll", LIB_ARENA);
    private static final SymbolLookup IMM32 = SymbolLookup.libraryLookup("imm32.dll", LIB_ARENA);
    private static final SymbolLookup DWMAPI = loadOptionalLib("dwmapi.dll");

    // ole32
    public static final MethodHandle CoInitializeEx = downcall(OLE32, "CoInitializeEx",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));

    // kernel32
    public static final MethodHandle GetModuleHandleW = downcall(KERNEL32, "GetModuleHandleW",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle GlobalAlloc = downcall(KERNEL32, "GlobalAlloc",
            FunctionDescriptor.of(ADDRESS, JAVA_INT, JAVA_LONG));
    public static final MethodHandle GlobalLock = downcall(KERNEL32, "GlobalLock",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle GlobalUnlock = downcall(KERNEL32, "GlobalUnlock",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));

    // user32
    public static final MethodHandle SetProcessDpiAwarenessContext = downcallOptional(USER32, "SetProcessDpiAwarenessContext",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle GetDpiForWindow = downcallOptional(USER32, "GetDpiForWindow",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle RegisterClassExW = downcall(USER32, "RegisterClassExW",
            FunctionDescriptor.of(JAVA_SHORT, ADDRESS));
    public static final MethodHandle CreateWindowExW = downcall(USER32, "CreateWindowExW",
            FunctionDescriptor.of(ADDRESS,
                    JAVA_INT, ADDRESS, ADDRESS, JAVA_INT,
                    JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT,
                    ADDRESS, ADDRESS, ADDRESS, ADDRESS));
    public static final MethodHandle ShowWindow = downcall(USER32, "ShowWindow",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
    public static final MethodHandle UpdateWindow = downcall(USER32, "UpdateWindow",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle DestroyWindow = downcall(USER32, "DestroyWindow",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle SetWindowTextW = downcall(USER32, "SetWindowTextW",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle DefWindowProcW = downcall(USER32, "DefWindowProcW",
            FunctionDescriptor.of(JAVA_LONG, ADDRESS, JAVA_INT, JAVA_LONG, JAVA_LONG));
    public static final MethodHandle GetMessageW = downcall(USER32, "GetMessageW",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, JAVA_INT));
    public static final MethodHandle TranslateMessage = downcall(USER32, "TranslateMessage",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle DispatchMessageW = downcall(USER32, "DispatchMessageW",
            FunctionDescriptor.of(JAVA_LONG, ADDRESS));
    public static final MethodHandle PostQuitMessage = downcall(USER32, "PostQuitMessage",
            FunctionDescriptor.ofVoid(JAVA_INT));
    public static final MethodHandle PostMessageW = downcall(USER32, "PostMessageW",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_LONG, JAVA_LONG));
    public static final MethodHandle SendMessageW = downcall(USER32, "SendMessageW",
            FunctionDescriptor.of(JAVA_LONG, ADDRESS, JAVA_INT, JAVA_LONG, JAVA_LONG));
    public static final MethodHandle IsZoomed = downcall(USER32, "IsZoomed",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle GetWindowRect = downcall(USER32, "GetWindowRect",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle InvalidateRect = downcall(USER32, "InvalidateRect",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT));
    public static final MethodHandle BeginPaint = downcall(USER32, "BeginPaint",
            FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));
    public static final MethodHandle EndPaint = downcall(USER32, "EndPaint",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle GetClientRect = downcall(USER32, "GetClientRect",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle GetSystemMetrics = downcall(USER32, "GetSystemMetrics",
            FunctionDescriptor.of(JAVA_INT, JAVA_INT));
    public static final MethodHandle SetWindowPos = downcall(USER32, "SetWindowPos",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT));
    public static final MethodHandle LoadCursorW = downcall(USER32, "LoadCursorW",
            FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));
    public static final MethodHandle SetCursor = downcall(USER32, "SetCursor",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle GetKeyState = downcall(USER32, "GetKeyState",
            FunctionDescriptor.of(JAVA_SHORT, JAVA_INT));
    public static final MethodHandle SetCapture = downcall(USER32, "SetCapture",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle ReleaseCapture = downcall(USER32, "ReleaseCapture",
            FunctionDescriptor.of(JAVA_INT));
    public static final MethodHandle GetDC = downcall(USER32, "GetDC",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle ReleaseDC = downcall(USER32, "ReleaseDC",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle OpenClipboard = downcall(USER32, "OpenClipboard",
            FunctionDescriptor.of(JAVA_INT, ADDRESS));
    public static final MethodHandle CloseClipboard = downcall(USER32, "CloseClipboard",
            FunctionDescriptor.of(JAVA_INT));
    public static final MethodHandle EmptyClipboard = downcall(USER32, "EmptyClipboard",
            FunctionDescriptor.of(JAVA_INT));
    public static final MethodHandle GetClipboardData = downcall(USER32, "GetClipboardData",
            FunctionDescriptor.of(ADDRESS, JAVA_INT));
    public static final MethodHandle SetClipboardData = downcall(USER32, "SetClipboardData",
            FunctionDescriptor.of(ADDRESS, JAVA_INT, ADDRESS));

    // gdi32
    public static final MethodHandle StretchDIBits = downcall(GDI32, "StretchDIBits",
            FunctionDescriptor.of(JAVA_INT,
                    ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT,
                    JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT,
                    ADDRESS, ADDRESS, JAVA_INT, JAVA_INT));

    // imm32
    public static final MethodHandle ImmGetContext = downcallOptional(IMM32, "ImmGetContext",
            FunctionDescriptor.of(ADDRESS, ADDRESS));
    public static final MethodHandle ImmSetCompositionWindow = downcallOptional(IMM32, "ImmSetCompositionWindow",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    public static final MethodHandle ImmReleaseContext = downcallOptional(IMM32, "ImmReleaseContext",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    // dwmapi (Windows 11 rounded corners + shadow for custom title bar windows)
    public static final MethodHandle DwmExtendFrameIntoClientArea = DWMAPI != null
            ? downcallOptional(DWMAPI, "DwmExtendFrameIntoClientArea", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS))
            : null;
    public static final MethodHandle DwmSetWindowAttribute = DWMAPI != null
            ? downcallOptional(DWMAPI, "DwmSetWindowAttribute", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, JAVA_INT))
            : null;

    private static SymbolLookup loadOptionalLib(String name) {
        try {
            return SymbolLookup.libraryLookup(name, LIB_ARENA);
        } catch (Throwable t) {
            return null;
        }
    }

    private Win32Native() {}

    private static MethodHandle downcall(SymbolLookup lib, String name, FunctionDescriptor desc) {
        MemorySegment sym = lib.find(name)
                .orElseThrow(() -> new UnsatisfiedLinkError("Missing Win32 symbol: " + name));
        return LINKER.downcallHandle(sym, desc);
    }

    private static MethodHandle downcallOptional(SymbolLookup lib, String name, FunctionDescriptor desc) {
        return lib.find(name).map(sym -> LINKER.downcallHandle(sym, desc)).orElse(null);
    }

    public static void initDpiAndCom() {
        try {
            int _hr = (int) CoInitializeEx.invokeExact(MemorySegment.NULL, COINIT_APARTMENTTHREADED);
        } catch (Throwable ignored) {}
        try {
            if (SetProcessDpiAwarenessContext != null) {
                int _ok = (int) SetProcessDpiAwarenessContext.invokeExact(
                        MemorySegment.ofAddress(DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2));
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isKeyDown(int vk) {
        try {
            short state = (short) GetKeyState.invokeExact(vk);
            return (state & 0x8000) != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String getClipboardText() {
        try {
            if ((int) OpenClipboard.invokeExact(MemorySegment.NULL) == 0) return "";
            try {
                MemorySegment handle = (MemorySegment) GetClipboardData.invokeExact(CF_UNICODETEXT);
                if (ComSupport.isNull(handle)) return "";
                MemorySegment ptr = (MemorySegment) GlobalLock.invokeExact(handle);
                if (ComSupport.isNull(ptr)) return "";
                try {
                    return ComSupport.readUtf16(ptr, 65536);
                } finally {
                    int _u = (int) GlobalUnlock.invokeExact(handle);
                }
            } finally {
                int _c = (int) CloseClipboard.invokeExact();
            }
        } catch (Throwable t) {
            return "";
        }
    }

    public static void setClipboardText(String text) {
        String s = text == null ? "" : text;
        try {
            if ((int) OpenClipboard.invokeExact(MemorySegment.NULL) == 0) return;
            try {
                int _e = (int) EmptyClipboard.invokeExact();
                long bytes = (s.length() + 1L) * 2L;
                MemorySegment hMem = (MemorySegment) GlobalAlloc.invokeExact(GMEM_MOVEABLE, bytes);
                if (ComSupport.isNull(hMem)) return;
                MemorySegment ptr = (MemorySegment) GlobalLock.invokeExact(hMem);
                if (!ComSupport.isNull(ptr)) {
                    MemorySegment dst = ptr.reinterpret(bytes);
                    for (int i = 0; i < s.length(); i++) {
                        dst.setAtIndex(java.lang.foreign.ValueLayout.JAVA_CHAR, i, s.charAt(i));
                    }
                    dst.setAtIndex(java.lang.foreign.ValueLayout.JAVA_CHAR, s.length(), '\0');
                    int _u = (int) GlobalUnlock.invokeExact(hMem);
                    MemorySegment _s = (MemorySegment) SetClipboardData.invokeExact(CF_UNICODETEXT, hMem);
                }
            } finally {
                int _c = (int) CloseClipboard.invokeExact();
            }
        } catch (Throwable ignored) {}
    }
}
