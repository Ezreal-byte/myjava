package io.myjava.ui.state;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Derived reactive value that recomputes lazily when any read upstream {@link Signal} changes.
 */
public final class Computed<T> {
    private final Supplier<T> supplier;
    private final Signal<T> backing;
    private final List<AutoCloseable> subscriptions = new ArrayList<>();

    public Computed(Supplier<T> supplier) {
        this.supplier = supplier;
        this.backing = Signal.of(null);
        recompute();
    }

    public static <T> Computed<T> of(Supplier<T> supplier) {
        return new Computed<>(supplier);
    }

    public T get() {
        return backing.get();
    }

    private void recompute() {
        for (AutoCloseable c : subscriptions) {
            try { c.close(); } catch (Exception ignored) {}
        }
        subscriptions.clear();

        final Object[] holder = new Object[1];
        Set<Signal<?>> deps = ReactiveContext.trackReads(() -> holder[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T val = (T) holder[0];
        backing.set(val);

        for (Signal<?> dep : deps) {
            subscriptions.add(dep.subscribe(_ -> recompute()));
        }
    }
}
