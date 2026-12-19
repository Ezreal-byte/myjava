package io.myjava.platform.win32;

import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import static org.junit.jupiter.api.Assertions.*;

@EnabledOnOs(OS.WINDOWS)
class Win32NativeSmokeTest {

    @Test
    void directWriteShapesLatinAndCjkWithHitTesting() {
        try (DirectWriteTextShaper shaper = new DirectWriteTextShaper()) {
            ShapedText latin = shaper.shape("Hello MyJava!", FontSpec.of(16f), 400f, TextAlign.LEFT);
            assertTrue(latin.width() > 50f, "Expected positive Latin width, got " + latin.width());
            assertTrue(latin.height() >= 16f, "Expected positive Latin height, got " + latin.height());
            assertTrue(latin.caretXForIndex(5) > 0f);
            assertEquals(0, latin.hitTestPoint(0f, 4f));
            assertEquals("Hello MyJava!".length(), latin.hitTestPoint(500f, 4f));

            ShapedText cjk = shaper.shape("纯Java桌面框架", FontSpec.of(16f), 400f, TextAlign.LEFT);
            assertTrue(cjk.width() > 60f, "Expected positive CJK width, got " + cjk.width());
        }
    }

    @Test
    void d3d11AndDirect2DDeviceInitializesViaPureFfm() {
        assertTrue(D3D11GpuSurface.probeDeviceAvailable(),
                "Expected Direct3D 11 + Direct2D 1.1 device initialization to succeed via Java 25 FFM");
    }
}
