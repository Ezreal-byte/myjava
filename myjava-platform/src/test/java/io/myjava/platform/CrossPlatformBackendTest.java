package io.myjava.platform;

import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.platform.linux.LinuxPlatformBackend;
import io.myjava.platform.linux.PangoTextShaper;
import io.myjava.platform.macos.CoreTextShaper;
import io.myjava.platform.macos.MacOsPlatformBackend;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrossPlatformBackendTest {

    @Test
    void macOsAndLinuxBackendsInstantiateAndCloseCleanly() {
        try (MacOsPlatformBackend mac = new MacOsPlatformBackend();
             LinuxPlatformBackend linux = new LinuxPlatformBackend()) {
            assertTrue(mac.name().contains("Cocoa") && mac.name().contains("Metal"));
            assertTrue(linux.name().contains("XCB") && linux.name().contains("Vulkan"));

            mac.clipboard().setText("mac-clip");
            assertEquals("mac-clip", mac.clipboard().getText());
            linux.clipboard().setText("linux-clip");
            assertEquals("linux-clip", linux.clipboard().getText());
            assertNotNull(mac.textShaper());
            assertNotNull(linux.textShaper());
        }
    }

    @Test
    void coreTextAndPangoShapersDegradeCleanlyOffPlatform() {
        FontSpec font = new FontSpec("Inter", 14f, FontSpec.WEIGHT_REGULAR, false);

        try (CoreTextShaper ct = new CoreTextShaper();
             PangoTextShaper pango = new PangoTextShaper()) {
            ShapedText s1 = ct.shape("Hello MyJava", font, 300f, TextAlign.LEFT);
            ShapedText s2 = pango.shape("Hello MyJava", font, 300f, TextAlign.LEFT);
            assertTrue(s1.width() > 0f);
            assertTrue(s1.height() > 0f);
            assertTrue(s2.width() > 0f);
            assertTrue(s2.height() > 0f);
        }
    }

    @Test
    void platformRegistryResolvesHeadlessWhenConfigured() {
        String prev = System.getProperty("myjava.backend");
        try {
            System.setProperty("myjava.backend", "headless");
            try (PlatformBackend headless = PlatformRegistry.createDefault()) {
                assertTrue(headless.name().toLowerCase().contains("headless"));
            }
        } finally {
            if (prev == null) System.clearProperty("myjava.backend");
            else System.setProperty("myjava.backend", prev);
        }
    }
}
