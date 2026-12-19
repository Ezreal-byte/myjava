package io.myjava.ui.state;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Thread-local dependency tracker for fine-grained reactive Signals.
 */
public final class ReactiveContext {
    private static final ThreadLocal<Set<Signal<?>>> TRACKER = new ThreadLocal<>();

    private ReactiveContext() {}

    public static void recordRead(Signal<?> signal) {
        Set<Signal<?>> set = TRACKER.get();
        if (set != null) {
            set.add(signal);
        }
    }

    public static Set<Signal<?>> trackReads(Runnable action) {
        Set<Signal<?>> prev = TRACKER.get();
        Set<Signal<?>> current = new LinkedHashSet<>();
        TRACKER.set(current);
        try {
            action.run();
            return current;
        } finally {
            if (prev == null) {
                TRACKER.remove();
            } else {
                TRACKER.set(prev);
            }
        }
    }
}
