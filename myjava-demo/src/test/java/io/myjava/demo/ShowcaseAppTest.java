package io.myjava.demo;

import io.myjava.platform.KeyCode;
import io.myjava.test.UiTestHarness;
import io.myjava.ui.i18n.I18n;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive headless acceptance test for the 55+ component Left-Sidebar Studio Demo.
 * Covers all 8 sidebar pages, real .properties i18n (zh_CN/en_US/ja_JP), 6-preset ThemeManager,
 * interactive controls, overlays, custom TitleBar, and Idle: zero frames.
 */
class ShowcaseAppTest {

    @BeforeEach
    void resetLocaleBefore() {
        I18n.setLocale(Locale.SIMPLIFIED_CHINESE);
    }

    @AfterEach
    void resetLocaleAfter() {
        I18n.setLocale(Locale.SIMPLIFIED_CHINESE);
    }

    @Test
    void fullComponentLibraryStudioHeadlessAcceptance() throws Exception {
        try (var test = UiTestHarness.mount(ShowcaseApp.buildApp())) {
            // 1. Overview page renders in default Simplified Chinese & obeys Idle: 0 frames
            test.assertTextPresent("MyJava UI");
            test.assertTextPresent("概览、真实 i18n 与多主题引擎");
            test.assertTextPresent("静置: 0 帧");
            test.assertIdleZeroFrames();

            // 2. Real UTF-8 .properties I18n switching (zh_CN -> en_US -> ja_JP -> zh_CN)
            test.findByTestId("lang-en").click();
            test.assertTextPresent("Overview, Real i18n & Multi-Theme Engine");
            test.assertTextPresent("Idle: 0 frames");

            test.findByTestId("lang-ja").click();
            test.assertTextPresent("概要・多言語 i18n・マルチテーマ");

            test.findByTestId("lang-zh").click();
            test.assertTextPresent("概览、真实 i18n 与多主题引擎");

            // 3. Multi-Theme presets & PPM snapshot export
            Path lightPpm = Path.of("target", "studio-light.ppm");
            Files.createDirectories(lightPpm.getParent());
            test.pixelBuffer().writePpm(lightPpm);
            assertTrue(Files.size(lightPpm) > 100_000);

            test.findByTestId("theme-dark").click();
            test.findByTestId("theme-ocean_dark").click();
            Path darkPpm = Path.of("target", "studio-dark.ppm");
            test.pixelBuffer().writePpm(darkPpm);
            assertTrue(Files.size(darkPpm) > 100_000);
            test.findByTestId("theme-rose").click();
            test.assertIdleZeroFrames();

            // 4. Buttons & Actions page
            test.findByTestId("nav-buttons").click();
            test.assertTextPresent("按钮、操作组与菜单");
            test.findByTestId("demo-btn-primary").click();
            test.assertTextPresent("Clicks: 1");
            test.findByTestId("demo-segmented").click();
            test.findByTestId("demo-dropdown").click();
            test.pressKey(KeyCode.ESCAPE);

            // 5. Forms & Rich Inputs page
            test.findByTestId("nav-forms").click();
            test.assertTextPresent("完整表单与高级输入控件");
            test.findByTestId("input-name").click();
            test.shortcut("Ctrl+A");
            test.typeText("MyJava Studio User");
            test.assertTextPresent("MyJava Studio User");
            test.findByTestId("demo-cb1").click();
            test.findByTestId("demo-sw1").click();
            test.findByTestId("demo-number").click();
            test.findByTestId("demo-rating").click();
            test.findByTestId("demo-date").click();
            test.assertIdleZeroFrames();

            // 6. Layout & Surfaces page
            test.findByTestId("nav-layout").click();
            test.assertTextPresent("弹性布局与交互容器");
            test.assertTextPresent("Interactive SplitPane");
            test.findByTestId("demo-acc-2").click();
            test.assertTextPresent("java.lang.foreign");

            // 7. Display & Media page
            test.findByTestId("nav-display").click();
            test.assertTextPresent("展示、头像、标签与代码块");
            test.findByTestId("demo-chip-java").click();
            test.assertTextPresent("Avatars, Badges, Tags & Chips");

            // 8. Data & Charts page (Table, TreeView, ListView, BarChart, Timeline)
            test.findByTestId("nav-data").click();
            test.assertTextPresent("数据表格、树形目录与矢量图表");
            test.findByTestId("demo-table").click();
            test.findByTestId("demo-tree").click();
            test.findByTestId("demo-listview").click();
            test.pressKey(KeyCode.DOWN);
            test.pressKey(KeyCode.UP);
            test.assertTextPresent("BarChart & Sparkline");

            // 9. Navigation page (Tabs, Breadcrumb, Stepper, Pagination)
            test.findByTestId("nav-navigation").click();
            test.assertTextPresent("导航、面包屑、分页与步骤条");
            test.findByTestId("demo-inner-tabs").click();
            test.findByTestId("demo-stepper").click();

            // 10. Feedback & Overlays page (Dialog, Drawer, Toast, Popover, CommandPalette, A11y Tree)
            test.findByTestId("nav-feedback").click();
            test.assertTextPresent("反馈提示、模态弹窗、抽屉与运行时诊断");
            test.assertTextPresent("Live Accessibility Tree & Runtime Snapshot");

            test.findByTestId("btn-push-toast").click();
            test.assertTextPresent("Build Complete");

            test.findByTestId("btn-open-dialog").click();
            test.assertTextPresent("User: MyJava Studio User");
            test.pressKey(KeyCode.ESCAPE);
            test.assertTextAbsent("User: MyJava Studio User");

            test.findByTestId("btn-open-drawer").click();
            test.assertTextPresent("Slide-Over Inspector Drawer");
            test.pressKey(KeyCode.ESCAPE);
            test.assertTextAbsent("Slide-Over Inspector Drawer");

            // Global CommandPalette via Ctrl+K + live search filtering
            test.shortcut("Ctrl+K");
            test.assertTextPresent("Command Palette");
            test.findByTestId("cmd-search").click();
            test.typeText("Theme");
            test.assertTextPresent("Toggle Dark / Light Theme");
            test.pressKey(KeyCode.ESCAPE);

            // Custom TitleBar Maximize/Restore
            assertFalse(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertTrue(test.window().isMaximized());
            test.findByTestId("win-maximize").click();
            assertFalse(test.window().isMaximized());

            // Return to Overview via Ctrl+1 and verify zero-frame idle invariant
            test.shortcut("Ctrl+1");
            test.assertTextPresent("概览、真实 i18n 与多主题引擎");
            test.assertIdleZeroFrames();
        }
    }
}
