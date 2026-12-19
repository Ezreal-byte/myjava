package io.myjava.gfx.util;

/**
 * Lightweight runtime memory telemetry helper.
 */
public final class MemoryMetrics {
    private MemoryMetrics() {}

    public static double heapUsedMb() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
    }

    public static double heapCommittedMb() {
        return Runtime.getRuntime().totalMemory() / (1024.0 * 1024.0);
    }

    public static double heapMaxMb() {
        return Runtime.getRuntime().maxMemory() / (1024.0 * 1024.0);
    }

    public static String summary() {
        return String.format("Heap %.1f / %.1f MB", heapUsedMb(), heapCommittedMb());
    }
}
