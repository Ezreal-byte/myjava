package io.myjava.ui;

import io.myjava.gfx.paint.Color;
import io.myjava.ui.components.*;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.FlexDirection;
import io.myjava.ui.state.Signal;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Concise static DSL factory exposing all 55+ native MyJava UI components.
 * <pre>{@code
 * import static io.myjava.ui.Ui.*;
 * }</pre>
 */
public final class Ui {
    private Ui() {}

    // Chrome & Brand
    public static BrandLogo brandLogo(float size) { return new BrandLogo(size); }
    public static TitleBar titleBar(UiNode left, UiNode center, UiNode right) { return new TitleBar(left, center, right); }

    // Layout & Surfaces
    public static FlexBox box() { return new FlexBox(FlexDirection.COLUMN); }
    public static FlexBox column() { return new FlexBox(FlexDirection.COLUMN); }
    public static FlexBox row() { return new FlexBox(FlexDirection.ROW); }
    public static FlexBox card() { return new FlexBox(FlexDirection.COLUMN).card(); }
    public static Stack stack() { return new Stack(); }
    public static Spacer spacer() { return new Spacer(); }
    public static Spacer spacer(float px) { return new Spacer(px); }
    public static Divider divider() { return new Divider(false); }
    public static Divider vDivider() { return new Divider(true); }
    public static ScrollView scrollView(UiNode content) { return new ScrollView(content); }
    public static SplitPane splitPane(UiNode left, UiNode right, float ratio) { return new SplitPane(left, right, ratio); }
    public static Accordion accordion(String title, UiNode content, boolean open) { return new Accordion(title, content, open); }
    public static <K> Dynamic<K> dynamic(Supplier<K> keySupplier, Function<K, UiNode> builder) {
        return new Dynamic<>(keySupplier, builder);
    }

    // Typography & Display
    public static Text text(String text) { return new Text(text); }
    public static Text text(Supplier<String> supplier) { return new Text(supplier); }
    public static Icon icon(Icon.Kind kind) { return new Icon(kind); }
    public static Icon icon(Icon.Kind kind, float size) { return new Icon(kind, size); }
    public static Badge badge(String label) { return new Badge(label); }
    public static Badge badge(Supplier<String> supplier) { return new Badge(supplier); }
    public static Tag tag(String label) { return new Tag(label); }
    public static Chip chip(String label, Signal<Boolean> selected) { return new Chip(label, selected); }
    public static Avatar avatar(String initials) { return new Avatar(initials); }
    public static Kbd kbd(String key) { return new Kbd(key); }
    public static CodeBlock codeBlock(String lang, String code) { return new CodeBlock(lang, code); }
    public static EmptyState emptyState(Icon.Kind icon, String title, String desc, UiNode action) {
        return new EmptyState(icon, title, desc, action);
    }
    public static Skeleton skeleton(float w, float h) { return new Skeleton(w, h); }
    public static StatCard statCard(String label, Supplier<String> val, String delta, Badge.Variant v, String sub) {
        return new StatCard(label, val, delta, v, sub);
    }

    // Buttons & Actions
    public static Button button(String label) { return new Button(label); }
    public static Button button(Supplier<String> label) { return new Button(label); }
    public static IconButton iconButton(Icon.Kind kind, String label) { return new IconButton(kind, label); }
    public static ButtonGroup buttonGroup(UiNode... buttons) { return new ButtonGroup(buttons); }
    public static <T> SegmentedControl<T> segmentedControl(Signal<T> selected, List<T> options) {
        return new SegmentedControl<>(selected, options);
    }
    public static DropdownMenu dropdownMenu(String label, List<DropdownMenu.MenuItem> items) {
        return new DropdownMenu(label, items);
    }

    // Forms & Inputs
    public static FormField formField(String label, boolean required, UiNode control,
                                      Supplier<String> hintOrError, Supplier<Boolean> hasError) {
        return new FormField(label, required, control, hintOrError, hasError);
    }
    public static TextInput textInput(Signal<String> value) { return new TextInput(value); }
    public static TextArea textArea(Signal<String> value) { return new TextArea(value); }
    public static NumberInput numberInput(Signal<Integer> value, int min, int max, int step) {
        return new NumberInput(value, min, max, step);
    }
    public static SearchInput searchInput(Signal<String> query, String placeholder) {
        return new SearchInput(query, placeholder);
    }
    public static Checkbox checkbox(Signal<Boolean> checked, String label) { return new Checkbox(checked, label); }
    public static Switch toggleSwitch(Signal<Boolean> on, String label) { return new Switch(on, label); }
    public static <T> RadioGroup<T> radioGroup(Signal<T> selected, List<T> options, boolean horizontal) {
        return new RadioGroup<>(selected, options, horizontal);
    }
    public static Slider slider(Signal<Float> value, float min, float max, float step) {
        return new Slider(value, min, max, step);
    }
    public static RangeSlider rangeSlider(Signal<Float> low, Signal<Float> high, float min, float max) {
        return new RangeSlider(low, high, min, max);
    }
    public static <T> Select<T> select(Signal<T> selected, List<T> options) { return new Select<>(selected, options); }
    public static Rating rating(Signal<Integer> value, int maxStars) { return new Rating(value, maxStars); }
    public static ColorPicker colorPicker(Signal<Color> selected) { return new ColorPicker(selected); }
    public static DatePicker datePicker(Signal<LocalDate> date) { return new DatePicker(date); }
    public static OtpInput otpInput(Signal<String> code, int length) { return new OtpInput(code, length); }

    // Data Display
    public static <T> Table<T> table(List<Table.Column<T>> cols, List<T> rows, Signal<Integer> sel) {
        return new Table<>(cols, rows, sel);
    }
    public static <T> ListView<T> listView(List<T> items, Signal<Integer> selectedIndex,
                                           Function<T, String> titleFn, Function<T, String> subtitleFn) {
        return new ListView<>(items, selectedIndex, titleFn, subtitleFn);
    }
    public static TreeView treeView(List<TreeView.TreeNode> roots, Signal<String> selectedId) {
        return new TreeView(roots, selectedId);
    }
    public static Timeline timeline(List<Timeline.Item> items) { return new Timeline(items); }
    public static BarChart barChart(List<BarChart.Datum> data) { return new BarChart(data); }
    public static Sparkline sparkline(List<Float> points) { return new Sparkline(points); }

    // Navigation
    public static Sidebar sidebar(Signal<String> activeKey, List<Sidebar.NavGroup> groups, float width) {
        return new Sidebar(activeKey, groups, width);
    }
    public static Tabs tabs(Signal<Integer> activeIndex, List<String> labels) { return new Tabs(activeIndex, labels); }
    public static Breadcrumb breadcrumb(List<String> segments, Consumer<Integer> onClick) {
        return new Breadcrumb(segments, onClick);
    }
    public static Pagination pagination(Signal<Integer> page, int totalPages) { return new Pagination(page, totalPages); }
    public static Stepper stepper(List<String> steps, Signal<Integer> activeStep) { return new Stepper(steps, activeStep); }

    // Feedback & Overlays
    public static Alert alert(Alert.Tone tone, String title, String message) { return new Alert(tone, title, message); }
    public static ProgressBar progressBar(Supplier<Float> value) { return new ProgressBar(value); }
    public static CircularProgress circularProgress(Supplier<Float> value, float diameter) {
        return new CircularProgress(value, diameter);
    }
    public static Spinner spinner(float size) { return new Spinner(size); }
    public static Dialog dialog(Signal<Boolean> open, String title, UiNode body, UiNode... actions) {
        return new Dialog(open, title, body, actions);
    }
    public static Drawer drawer(Signal<Boolean> open, String title, UiNode body) { return new Drawer(open, title, body); }
    public static Popover popover(String triggerLabel, UiNode content) { return new Popover(triggerLabel, content); }
    public static Tooltip tooltip(String tip, UiNode child) { return new Tooltip(tip, child); }
    public static CommandPalette commandPalette(Signal<Boolean> open, List<CommandPalette.Command> commands) {
        return new CommandPalette(open, commands);
    }
}
