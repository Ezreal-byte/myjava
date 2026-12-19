package io.myjava.ui;

import io.myjava.ui.components.*;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.state.Signal;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Concise static DSL factory for declaring native MyJava UI trees in pure Java.
 * <pre>{@code
 * import static io.myjava.ui.Ui.*;
 * }</pre>
 */
public final class Ui {
    private Ui() {}

    public static FlexBox box() { return new FlexBox(FlexDirection.COLUMN); }
    public static FlexBox column() { return new FlexBox(FlexDirection.COLUMN); }
    public static FlexBox row() { return new FlexBox(FlexDirection.ROW); }
    public static FlexBox card() { return new FlexBox(FlexDirection.COLUMN).card(); }
    public static Stack stack() { return new Stack(); }
    public static Spacer spacer() { return new Spacer(); }
    public static Spacer spacer(float px) { return new Spacer(px); }
    public static Divider divider() { return new Divider(false); }
    public static Divider vDivider() { return new Divider(true); }

    public static Text text(String text) { return new Text(text); }
    public static Text text(Supplier<String> supplier) { return new Text(supplier); }
    public static BrandLogo brandLogo(float size) { return new BrandLogo(size); }
    public static TitleBar titleBar(UiNode left, UiNode center, UiNode right) { return new TitleBar(left, center, right); }
    public static Badge badge(String label) { return new Badge(label); }
    public static Badge badge(Supplier<String> supplier) { return new Badge(supplier); }
    public static ProgressBar progressBar(Supplier<Float> value) { return new ProgressBar(value); }

    public static Button button(String label) { return new Button(label); }
    public static Button button(Supplier<String> label) { return new Button(label); }
    public static TextInput textInput(Signal<String> value) { return new TextInput(value); }
    public static TextArea textArea(Signal<String> value) { return new TextArea(value); }
    public static Checkbox checkbox(Signal<Boolean> checked, String label) { return new Checkbox(checked, label); }
    public static Switch toggleSwitch(Signal<Boolean> on, String label) { return new Switch(on, label); }
    public static <T> RadioGroup<T> radioGroup(Signal<T> selected, List<T> options, boolean horizontal) {
        return new RadioGroup<>(selected, options, horizontal);
    }
    public static Slider slider(Signal<Float> value, float min, float max, float step) {
        return new Slider(value, min, max, step);
    }
    public static <T> Select<T> select(Signal<T> selected, List<T> options) {
        return new Select<>(selected, options);
    }
    public static Tabs tabs(Signal<Integer> activeIndex, List<String> labels) {
        return new Tabs(activeIndex, labels);
    }
    public static ScrollView scrollView(UiNode content) { return new ScrollView(content); }
    public static <T> ListView<T> listView(List<T> items, Signal<Integer> selectedIndex,
                                           Function<T, String> titleFn, Function<T, String> subtitleFn) {
        return new ListView<>(items, selectedIndex, titleFn, subtitleFn);
    }
    public static Dialog dialog(Signal<Boolean> open, String title, UiNode body, UiNode... actions) {
        return new Dialog(open, title, body, actions);
    }
    public static <K> Dynamic<K> dynamic(Supplier<K> keySupplier, Function<K, UiNode> builder) {
        return new Dynamic<>(keySupplier, builder);
    }
}
