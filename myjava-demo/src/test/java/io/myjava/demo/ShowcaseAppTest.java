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
    void showcaseDemoSupportsChineseAndEnglishWithZeroIdleFrames() throws Exception {
        try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
            // Default Chinese UI renders cleanly and obeys Idle: 0 frames
            test.assertTextPresent("MyJava Studio");
            test.assertTextPresent("欢迎回来，陈明");
            test.assertIdleZeroFrames();

            // Click primary button -> Chinese counter updates
            test.findByTestId("btn-primary").click();
            test.assertTextPresent("点击: 1");
            test.assertIdleZeroFrames();

            // Switch to English via TitleBar language button
            test.findByTestId("btn-lang").click();
            test.assertTextPresent("Welcome back, 陈明");
            test.assertTextPresent("Clicks: 1");

            // Type into display name input -> header updates live
            test.findByTestId("input-name").click();
            test.shortcut("Ctrl+A");
            test.typeText("MyJava User");
            test.assertTextPresent("Welcome back, MyJava User");

            // Export CPU snapshot in Light mode
            Path lightPpm = Path.of("target", "demo-light.ppm");
            Files.createDirectories(lightPpm.getParent());
            test.pixelBuffer().writePpm(lightPpm);
            assertTrue(Files.size(lightPpm) > 100_000);

            // Toggle Dark theme via global shortcut Ctrl+D
            test.shortcut("Ctrl+D");
            Path darkPpm = Path.of("target", "demo-dark.ppm");
            test.pixelBuffer().writePpm(darkPpm);
            assertTrue(Files.size(darkPpm) > 100_000);

            // Switch back to Chinese via shortcut Ctrl+L
            test.shortcut("Ctrl+L");
            test.assertTextPresent("欢迎回来，MyJava User");

            // Open Modal Dialog & dismiss via Escape
            test.findByTestId("btn-dialog").click();
            test.assertTextPresent("构建配置摘要");
            test.pressKey(KeyCode.ESCAPE);
            test.assertTextAbsent("构建配置摘要");

            // Switch to Layout & List tab and navigate ListView
            test.findByRole(A11yRole.TAB, "布局与列表").click();
            test.assertTextPresent("视口虚拟化列表（200 项）");
            test.findByTestId("demo-listview").click();
            test.assertTextPresent("模块 #005");
            test.pressKey(KeyCode.DOWN);
            test.assertTextPresent("模块 #006");
            test.pressKey(KeyCode.UP);
            test.assertTextPresent("模块 #005");

            // Verify custom TitleBar window controls (Maximize/Restore)
            assertFalse(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertTrue(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertFalse(test.window().isMaximized());

            // Switch to Architecture Inspector tab via Ctrl+3
            test.shortcut("Ctrl+3");
            test.assertTextPresent("无障碍树实时快照");
            test.assertIdleZeroFrames();
        }
    }
}
