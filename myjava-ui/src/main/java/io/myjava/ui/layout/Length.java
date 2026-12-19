package io.myjava.ui.layout;

public sealed interface Length {
    Length AUTO = new Auto();
    Length FILL = new Fill();

    static Length px(float value) {
        return new Px(Math.max(0f, value));
    }

    static Length percent(float pct) {
        return new Percent(Math.clamp(pct, 0f, 100f));
    }

    record Auto() implements Length {}
    record Fill() implements Length {}
    record Px(float value) implements Length {}
    record Percent(float percent) implements Length {}
}
