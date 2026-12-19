package io.myjava.demo;

import io.myjava.a11y.A11yRole;
import io.myjava.platform.KeyCode;
import io.myjava.test.UiTestHarness;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ShowcaseAppTest {

    @Test
    void showcaseDemoRunsHeadlessWithZeroIdleFramesAndFullInteractivity() throws Exception {
        try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
            // Initial render complete; idle must render 0 extra frames
            test.assertTextPresent("MyJava Studio");
            test.assertTextPresent("Welcome back, Alex Chen");
            test.assertIdleZeroFrames();

            // Click primary button -> reactive badge updates
            test.findByTestId("btn-primary").click();
            test.assertTextPresent("Clicks: 1");
            test.assertIdleZeroFrames();

            // Type into display name input -> hero header updates live
            test.findByTestId("input-name").click();
            test.shortcut("Ctrl+A");
            test.typeText("Viva Java");
            test.assertTextPresent("Welcome back, Viva Java");

            // Export CPU snapshot in Light mode for visual verification
            Path lightPpm = Path.of("target", "demo-light.ppm");
            Files.createDirectories(lightPpm.getParent());
            test.pixelBuffer().writePpm(lightPpm);
            assertTrue(Files.size(lightPpm) > 100_000);

            // Toggle Dark theme via global shortcut Ctrl+D
            test.shortcut("Ctrl+D");
            Path darkPpm = Path.of("target", "demo-dark.ppm");
            test.pixelBuffer().writePpm(darkPpm);
            assertTrue(Files.size(darkPpm) > 100_000);

            // Open Modal Dialog & dismiss via Escape
            test.findByTestId("btn-dialog").click();
            test.assertTextPresent("Build Configuration Summary");
            test.pressKey(KeyCode.ESCAPE);
            test.assertTextAbsent("Build Configuration Summary");

            // Switch to Layout & List tab and navigate ListView
            test.findByRole(A11yRole.TAB, "Layout & List").click();
            test.assertTextPresent("Virtualized ListView (200 Items)");
            test.findByTestId("demo-listview").click();
            test.assertTextPresent("Component #005");
            test.pressKey(KeyCode.DOWN);
            test.assertTextPresent("Component #006");
            test.pressKey(KeyCode.UP);
            test.assertTextPresent("Component #005");

            // Verify custom TitleBar window controls (Maximize/Restore) work in headless mode
            assertFalse(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertTrue(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertFalse(test.window().isMaximized());

            // Switch to Architecture Inspector tab via Ctrl+3
            test.shortcut("Ctrl+3");
            test.assertTextPresent("Accessibility Tree Snapshot");
            test.assertIdleZeroFrames();
        }
    }
}
