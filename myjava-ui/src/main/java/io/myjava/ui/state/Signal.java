package io.myjava.ui.state;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Reactive state container. Mutating a Signal with a distinct value notifies subscribers
 * and schedules exactly one demand-driven frame.
 */
public final class Signal<T> {
    private T value;
    private final List<Consumer<T>> listeners = new CopyOnWriteArrayList<>();

    private Signal(T initialValue) {
        this.value = initialValue;
    }

    public static <T> Signal<T> of(T initialValue) {
        return new Signal<>(initialValue);
    }

    public T get() {
        ReactiveContext.recordRead(this);
        return value;
    }

    public T peek() {
        return value;
    }

    public void set(T newValue) {
        if (!Objects.equals(this.value, newValue)) {
            this.value = newValue;
            for (Consumer<T> l : listeners) {
                l.accept(newValue);
            }
        }
    }

    public void update(UnaryOperator<T> updater) {
        set(updater.apply(this.value));
    }

    public AutoCloseable subscribe(Consumer<T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }
}
