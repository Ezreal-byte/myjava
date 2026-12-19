package io.myjava.test;

import io.myjava.a11y.A11yRole;
import io.myjava.platform.KeyCode;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.input.Keymap;
import io.myjava.ui.state.Computed;
import io.myjava.ui.state.Signal;
import io.myjava.ui.theme.Theme;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.myjava.ui.Ui.*;
import static org.junit.jupiter.api.Assertions.*;

class UiComponentsHeadlessTest {

    @Test
    void reactiveCounterAndIdleZeroFrames() {
        Signal<Integer> count = Signal.of(0);
        Computed<String> doubled = Computed.of(() -> "Double: " + (count.get() * 2));

        UiNode root = column().padding(20).gap(12).children(
                text(() -> "Count: " + count.get()).id("counter"),
                text(doubled::get).id("doubled"),
                button("Increment").primary().onClick(() -> count.update(v -> v + 1))
        );

        try (var test = UiTestHarness.mount(root, 640, 400)) {
            test.assertTextPresent("Count: 0");
            test.assertTextPresent("Double: 0");
            test.assertIdleZeroFrames();

            long framesBefore = test.frameCount();
            test.findByRole(A11yRole.BUTTON, "Increment").click();
            test.assertTextPresent("Count: 1");
            test.assertTextPresent("Double: 2");
            assertTrue(test.frameCount() > framesBefore);
            test.assertIdleZeroFrames();
        }
    }

    @Test
    void textInputTypingSelectionAndClipboard() {
        Signal<String> name = Signal.of("Java");
        UiNode root = column().padding(16).children(
                textInput(name).id("name-input").placeholder("Your name")
        );

        try (var test = UiTestHarness.mount(root, 500, 200)) {
            test.findByTestId("name-input").click();
            test.typeText(" 25");
            assertEquals("Java 25", name.peek());

            test.pressKey(KeyCode.BACKSPACE);
            assertEquals("Java 2", name.peek());

            test.shortcut("Ctrl+A");
            test.shortcut("Ctrl+C");
            assertEquals("Java 2", test.backend().clipboard().getText());

            test.typeText("MyJava");
            assertEquals("MyJava", name.peek());

            test.shortcut("Ctrl+V");
            assertEquals("MyJavaJava 2", name.peek());
        }
    }

    @Test
    void formControlsCheckboxSwitchRadioSliderSelectTabsAndDialog() {
        Signal<Boolean> agree = Signal.of(false);
        Signal<Boolean> dark = Signal.of(false);
        Signal<String> tier = Signal.of("Pro");
        Signal<Float> volume = Signal.of(25f);
        Signal<String> engine = Signal.of("Direct3D 11");
        Signal<Integer> tab = Signal.of(0);
        Signal<Boolean> modalOpen = Signal.of(false);

        Keymap keymap = new Keymap();
        keymap.bind("Ctrl+D", "Toggle theme", () -> dark.update(v -> !v));

        UiNode main = column().padding(16).gap(10).children(
                tabs(tab, List.of("General", "Advanced")),
                checkbox(agree, "Accept terms"),
                toggleSwitch(dark, "Dark Mode"),
                radioGroup(tier, List.of("Starter", "Pro", "Enterprise"), true),
                slider(volume, 0f, 100f, 5f).id("vol"),
                progressBar(() -> volume.get() / 100f),
                select(engine, List.of("Direct3D 11", "Metal", "Vulkan")).id("eng"),
                button("Open Dialog").onClick(() -> modalOpen.set(true))
        );

        UiNode root = stack().children(
                main,
                dialog(modalOpen, "Confirm Action",
                        text("Proceed with native build?"),
                        button("Close").onClick(() -> modalOpen.set(false)))
        );

        try (var test = UiTestHarness.mount(root, 800, 650, () -> dark.get() ? Theme.dark() : Theme.light(), keymap)) {
            test.findByRole(A11yRole.CHECKBOX, "Accept terms").click();
            assertTrue(agree.peek());

            test.findByRole(A11yRole.SWITCH, "Dark Mode").click();
            assertTrue(dark.peek());

            // Global shortcut toggles back to Light
            test.shortcut("Ctrl+D");
            assertFalse(dark.peek());

            test.findByRole(A11yRole.RADIO, "Enterprise").click();
            assertEquals("Enterprise", tier.peek());

            // Select dropdown opens overlay and selects second item
            var selRef = test.findByTestId("eng");
            selRef.click();
            test.clickAt(selRef.bounds().centerX(), selRef.bounds().bottom() + 6f + 34f + 17f);
            assertEquals("Metal", engine.peek());

            // Tab switching
            test.findByRole(A11yRole.TAB, "Advanced").click();
            assertEquals(1, tab.peek());

            // Modal Dialog opens and closes via Escape
            test.findByRole(A11yRole.BUTTON, "Open Dialog").click();
            test.assertTextPresent("Proceed with native build?");
            test.pressKey(KeyCode.ESCAPE);
            test.assertTextAbsent("Proceed with native build?");
        }
    }

    @Test
    void focusTabTraversalAndListViewNavigation() {
        Signal<Integer> selIdx = Signal.of(0);
        List<String> items = List.of("Alpha", "Beta", "Gamma", "Delta");
        UiNode root = column().padding(16).gap(12).children(
                button("First").id("b1"),
                button("Second").id("b2"),
                listView(items, selIdx, s -> s, _ -> "item").id("list")
        );

        try (var test = UiTestHarness.mount(root, 500, 400)) {
            test.pressKey(KeyCode.TAB);
            assertTrue(test.findByTestId("b1").node().state().focused());

            test.pressKey(KeyCode.TAB);
            assertTrue(test.findByTestId("b2").node().state().focused());

            test.pressKey(KeyCode.TAB);
            assertTrue(test.findByTestId("list").node().state().focused());

            test.pressKey(KeyCode.DOWN);
            assertEquals(1, selIdx.peek());
            test.pressKey(KeyCode.DOWN);
            assertEquals(2, selIdx.peek());
            test.pressKey(KeyCode.UP);
            assertEquals(1, selIdx.peek());
        }
    }
}
