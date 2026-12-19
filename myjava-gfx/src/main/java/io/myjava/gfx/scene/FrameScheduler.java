package io.myjava.gfx.scene;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Demand-driven frame scheduler implementing the Viva "Idle: zero frames" invariant.
 * When nothing is dirty and no animation is active, zero frames are produced.
 */
public final class FrameScheduler {
    private final AtomicBoolean frameRequested = new AtomicBoolean(true);
    private final AtomicLong renderedFrames = new AtomicLong(0);
    private volatile int activeAnimations = 0;
    private volatile Runnable wakeCallback = () -> {};

    public void setWakeCallback(Runnable wakeCallback) {
        this.wakeCallback = wakeCallback != null ? wakeCallback : () -> {};
    }

    public void requestFrame() {
        if (frameRequested.compareAndSet(false, true)) {
            wakeCallback.run();
        }
    }

    public boolean isFramePending() {
        return frameRequested.get() || activeAnimations > 0;
    }

    public boolean consumeFrameRequest() {
        boolean pending = frameRequested.getAndSet(false);
        return pending || activeAnimations > 0;
    }

    public void recordFrameRendered() {
        renderedFrames.incrementAndGet();
    }

    public long renderedFrameCount() {
        return renderedFrames.get();
    }

    public void beginAnimation() {
        activeAnimations++;
        requestFrame();
    }

    public void endAnimation() {
        activeAnimations = Math.max(0, activeAnimations - 1);
    }

    public boolean isIdle() {
        return !isFramePending();
    }
}
