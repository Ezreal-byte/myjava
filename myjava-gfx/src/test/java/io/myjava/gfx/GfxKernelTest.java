package io.myjava.gfx;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.canvas.RecordingCanvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.scene.DamageTracker;
import io.myjava.gfx.scene.FrameScheduler;
import io.myjava.gfx.scene.Scene;
import io.myjava.gfx.scene.SceneNode;
import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GfxKernelTest {

    @Test
    void damageTrackerMergesDirtyRegionsAndResets() {
        DamageTracker dt = new DamageTracker();
        assertFalse(dt.hasDamage());
        dt.addDamage(Rect.of(10, 10, 50, 40));
        dt.addDamage(Rect.of(100, 80, 20, 20));
        assertTrue(dt.hasDamage());
        Rect union = dt.dirtyRegion(Rect.of(0, 0, 400, 300));
        assertEquals(Rect.of(10, 10, 110, 90), union);
        dt.reset();
        assertFalse(dt.hasDamage());
    }

    @Test
    void frameSchedulerEnforcesIdleZeroFrames() {
        FrameScheduler scheduler = new FrameScheduler();
        AtomicInteger wakes = new AtomicInteger();
        scheduler.setWakeCallback(wakes::incrementAndGet);

        // Initial frame pending
        assertTrue(scheduler.consumeFrameRequest());
        scheduler.recordFrameRendered();
        assertTrue(scheduler.isIdle());
        assertFalse(scheduler.consumeFrameRequest());

        // Coalesces repeated requests into one wake
        scheduler.requestFrame();
        scheduler.requestFrame();
        assertEquals(1, wakes.get());
        assertTrue(scheduler.consumeFrameRequest());
        assertFalse(scheduler.consumeFrameRequest());
    }

    @Test
    void retainedSceneAndCpuRasterizerRenderCrispPixels() {
        CpuRasterizer rasterizer = new CpuRasterizer(200, 120);
        Scene scene = new Scene();
        scene.setClearColor(Color.hex("#FFFFFF"));

        SceneNode card = new SceneNode(1L);
        card.setBounds(Rect.of(20, 20, 160, 80));
        RecordingCanvas rec = new RecordingCanvas();
        rec.fillRoundedRect(Rect.of(20, 20, 160, 80), CornerRadius.all(12f), Color.hex("#4F46E5"));
        ShapedText txt = FallbackTextShaper.INSTANCE.shape("MyJava", FontSpec.of(16f));
        rec.drawText(txt, 40, 50, Color.WHITE);
        card.setDisplayList(rec.finish());

        Rect vp = Rect.of(0, 0, 200, 120);
        scene.setRoot(card, vp);

        Canvas c1 = rasterizer.beginFrame(1.0f);
        assertTrue(scene.render(c1, vp));
        // Second render with zero changes skips work completely!
        assertFalse(scene.render(c1, vp));

        // Corner outside rounded radius remains background white
        assertEquals(Color.WHITE, rasterizer.buffer().getPixel(20, 20));
        // Center interior pixel is indigo primary
        assertEquals(Color.hex("#4F46E5"), rasterizer.buffer().getPixel(100, 30));
    }
}
