package io.myjava.gfx.cpu;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.FallbackTextShaper;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextLine;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pure Java anti-aliased SDF software Canvas targeting a {@link PixelBuffer}.
 * Used both as the No-GPU fallback backend and for Headless visual tests.
 */
public final class CpuCanvas implements Canvas {
    private record State(float tx, float ty, Rect clip, float opacity) {}

    private final PixelBuffer buffer;
    private final float dpiScale;
    private final Deque<State> stack = new ArrayDeque<>();
    private final Deque<Float> opacityStack = new ArrayDeque<>();
    private float tx = 0f;
    private float ty = 0f;
    private Rect clip;
    private float opacity = 1f;

    public CpuCanvas(PixelBuffer buffer, float dpiScale) {
        this.buffer = buffer;
        this.dpiScale = Math.max(0.5f, dpiScale);
        this.clip = new Rect(0, 0, buffer.width(), buffer.height());
    }

    @Override
    public void clear(Color color) {
        buffer.clear(color);
    }

    @Override
    public void save() {
        stack.push(new State(tx, ty, clip, opacity));
    }

    @Override
    public void restore() {
        if (!stack.isEmpty()) {
            State s = stack.pop();
            tx = s.tx;
            ty = s.ty;
            clip = s.clip;
            opacity = s.opacity;
        }
    }

    @Override
    public void translate(float dx, float dy) {
        tx += dx;
        ty += dy;
    }

    @Override
    public void clipRect(Rect rect) {
        Rect dev = toDevice(rect);
        clip = clip.intersect(dev);
    }

    @Override
    public void clipRoundedRect(Rect rect, CornerRadius radius) {
        clipRect(rect);
    }

    @Override
    public void pushOpacity(float op) {
        opacityStack.push(opacity);
        opacity = opacity * Math.clamp(op, 0f, 1f);
    }

    @Override
    public void popOpacity() {
        if (!opacityStack.isEmpty()) {
            opacity = opacityStack.pop();
        }
    }

    @Override
    public void fillRect(Rect rect, Color color) {
        if (color.isTransparent() || rect.isEmpty()) return;
        fillRoundedRect(rect, CornerRadius.ZERO, color);
    }

    @Override
    public void fillRectGradient(Rect rect, LinearGradient gradient) {
        fillRoundedRectGradient(rect, CornerRadius.ZERO, gradient);
    }

    @Override
    public void strokeRect(Rect rect, Stroke stroke) {
        strokeRoundedRect(rect, CornerRadius.ZERO, stroke);
    }

    @Override
    public void fillRoundedRect(Rect rect, CornerRadius radius, Color color) {
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent() || rect.isEmpty()) return;
        Rect dev = toDevice(rect);
        Rect vis = dev.intersect(clip);
        if (vis.isEmpty()) return;

        float r = Math.min(radius.uniformOrMax() * dpiScale, Math.min(dev.width(), dev.height()) * 0.5f);
        int x0 = Math.max(0, (int) Math.floor(vis.left()));
        int y0 = Math.max(0, (int) Math.floor(vis.top()));
        int x1 = Math.min(buffer.width(), (int) Math.ceil(vis.right()));
        int y1 = Math.min(buffer.height(), (int) Math.ceil(vis.bottom()));

        int cr = eff.red(), cg = eff.green(), cb = eff.blue(), ca = eff.alpha();
        if (r <= 0.5f) {
            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    buffer.blendPixel(x, y, cr, cg, cb, ca);
                }
            }
            return;
        }

        float cx = dev.centerX();
        float cy = dev.centerY();
        float hx = dev.width() * 0.5f - r;
        float hy = dev.height() * 0.5f - r;

        for (int y = y0; y < y1; y++) {
            float py = y + 0.5f - cy;
            float qy = Math.max(Math.abs(py) - hy, 0f);
            for (int x = x0; x < x1; x++) {
                float px = x + 0.5f - cx;
                float qx = Math.max(Math.abs(px) - hx, 0f);
                float dist = (float) Math.hypot(qx, qy) - r;
                if (dist <= -0.5f) {
                    buffer.blendPixel(x, y, cr, cg, cb, ca);
                } else if (dist < 0.5f) {
                    float cov = 0.5f - dist;
                    buffer.blendPixel(x, y, cr, cg, cb, Math.round(ca * cov));
                }
            }
        }
    }

    @Override
    public void fillRoundedRectGradient(Rect rect, CornerRadius radius, LinearGradient gradient) {
        if (rect.isEmpty()) return;
        Rect dev = toDevice(rect);
        Rect vis = dev.intersect(clip);
        if (vis.isEmpty()) return;

        float r = Math.min(radius.uniformOrMax() * dpiScale, Math.min(dev.width(), dev.height()) * 0.5f);
        int x0 = Math.max(0, (int) Math.floor(vis.left()));
        int y0 = Math.max(0, (int) Math.floor(vis.top()));
        int x1 = Math.min(buffer.width(), (int) Math.ceil(vis.right()));
        int y1 = Math.min(buffer.height(), (int) Math.ceil(vis.bottom()));

        float cx = dev.centerX();
        float cy = dev.centerY();
        float hx = dev.width() * 0.5f - r;
        float hy = dev.height() * 0.5f - r;
        float gx = gradient.endX() - gradient.startX();
        float gy = gradient.endY() - gradient.startY();
        float gLenSq = Math.max(1e-5f, gx * gx + gy * gy);

        for (int y = y0; y < y1; y++) {
            float py = y + 0.5f - cy;
            float qy = Math.max(Math.abs(py) - hy, 0f);
            float ny = dev.height() > 0f ? (y + 0.5f - dev.top()) / dev.height() : 0f;
            for (int x = x0; x < x1; x++) {
                float px = x + 0.5f - cx;
                float qx = Math.max(Math.abs(px) - hx, 0f);
                float dist = r <= 0.5f ? -1f : (float) Math.hypot(qx, qy) - r;
                if (dist >= 0.5f) continue;
                float cov = dist <= -0.5f ? 1f : (0.5f - dist);
                float nx = dev.width() > 0f ? (x + 0.5f - dev.left()) / dev.width() : 0f;
                float t = ((nx - gradient.startX()) * gx + (ny - gradient.startY()) * gy) / gLenSq;
                Color c = gradient.startColor().lerp(gradient.endColor(), t).multiplyAlpha(opacity * cov);
                buffer.blendPixel(x, y, c.red(), c.green(), c.blue(), c.alpha());
            }
        }
    }

    @Override
    public void strokeRoundedRect(Rect rect, CornerRadius radius, Stroke stroke) {
        if (!stroke.isVisible() || rect.isEmpty()) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;

        Rect dev = toDevice(rect);
        float sw = Math.max(1f, stroke.width() * dpiScale);
        Rect vis = dev.expand(sw).intersect(clip);
        if (vis.isEmpty()) return;

        float r = Math.min(radius.uniformOrMax() * dpiScale, Math.min(dev.width(), dev.height()) * 0.5f);
        int x0 = Math.max(0, (int) Math.floor(vis.left()));
        int y0 = Math.max(0, (int) Math.floor(vis.top()));
        int x1 = Math.min(buffer.width(), (int) Math.ceil(vis.right()));
        int y1 = Math.min(buffer.height(), (int) Math.ceil(vis.bottom()));

        float cx = dev.centerX();
        float cy = dev.centerY();
        float hx = Math.max(0f, dev.width() * 0.5f - r);
        float hy = Math.max(0f, dev.height() * 0.5f - r);
        float halfSw = sw * 0.5f;
        int cr = eff.red(), cg = eff.green(), cb = eff.blue(), ca = eff.alpha();

        for (int y = y0; y < y1; y++) {
            float py = y + 0.5f - cy;
            float ay = Math.abs(py) - hy;
            for (int x = x0; x < x1; x++) {
                float px = x + 0.5f - cx;
                float ax = Math.abs(px) - hx;
                float outside = (float) Math.hypot(Math.max(ax, 0f), Math.max(ay, 0f));
                float inside = Math.min(Math.max(ax, ay), 0f);
                float sdf = outside + inside - r;
                float d = Math.abs(sdf + halfSw) - halfSw;
                if (d < 0.5f) {
                    float cov = Math.clamp(0.5f - d, 0f, 1f);
                    buffer.blendPixel(x, y, cr, cg, cb, Math.round(ca * cov));
                }
            }
        }
    }

    @Override
    public void fillCircle(float cx, float cy, float radius, Color color) {
        fillRoundedRect(new Rect(cx - radius, cy - radius, radius * 2f, radius * 2f),
                CornerRadius.all(radius), color);
    }

    @Override
    public void strokeCircle(float cx, float cy, float radius, Stroke stroke) {
        strokeRoundedRect(new Rect(cx - radius, cy - radius, radius * 2f, radius * 2f),
                CornerRadius.all(radius), stroke);
    }

    @Override
    public void drawLine(float x1, float y1, float x2, float y2, Stroke stroke) {
        if (!stroke.isVisible()) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;
        float dx1 = (x1 + tx) * dpiScale;
        float dy1 = (y1 + ty) * dpiScale;
        float dx2 = (x2 + tx) * dpiScale;
        float dy2 = (y2 + ty) * dpiScale;
        float halfW = Math.max(0.5f, stroke.width() * dpiScale * 0.5f);

        Rect bounds = Rect.fromBounds(
                Math.min(dx1, dx2) - halfW - 1f, Math.min(dy1, dy2) - halfW - 1f,
                Math.max(dx1, dx2) + halfW + 1f, Math.max(dy1, dy2) + halfW + 1f
        ).intersect(clip);
        if (bounds.isEmpty()) return;

        float vx = dx2 - dx1;
        float vy = dy2 - dy1;
        float lenSq = Math.max(1e-5f, vx * vx + vy * vy);
        int x0 = Math.max(0, (int) Math.floor(bounds.left()));
        int y0 = Math.max(0, (int) Math.floor(bounds.top()));
        int x1i = Math.min(buffer.width(), (int) Math.ceil(bounds.right()));
        int y1i = Math.min(buffer.height(), (int) Math.ceil(bounds.bottom()));
        int cr = eff.red(), cg = eff.green(), cb = eff.blue(), ca = eff.alpha();

        for (int y = y0; y < y1i; y++) {
            float py = y + 0.5f - dy1;
            for (int x = x0; x < x1i; x++) {
                float px = x + 0.5f - dx1;
                float t = Math.clamp((px * vx + py * vy) / lenSq, 0f, 1f);
                float dist = (float) Math.hypot(px - vx * t, py - vy * t) - halfW;
                if (dist < 0.5f) {
                    float cov = Math.clamp(0.5f - dist, 0f, 1f);
                    buffer.blendPixel(x, y, cr, cg, cb, Math.round(ca * cov));
                }
            }
        }
    }

    @Override
    public void drawShadow(Rect rect, CornerRadius radius, BoxShadow shadow) {
        if (!shadow.isVisible() || rect.isEmpty()) return;
        int layers = Math.clamp((int) Math.ceil(shadow.blurRadius() / 3f), 2, 6);
        float baseAlpha = shadow.color().alphaF() / layers;
        for (int i = layers; i >= 1; i--) {
            float ratio = (float) i / layers;
            float expand = shadow.spread() + shadow.blurRadius() * ratio * 0.65f;
            Rect sr = rect.translate(shadow.offsetX(), shadow.offsetY()).expand(expand);
            CornerRadius cr = CornerRadius.all(radius.uniformOrMax() + expand * 0.5f);
            fillRoundedRect(sr, cr, shadow.color().withAlpha(baseAlpha * (1.2f - ratio * 0.6f)));
        }
    }

    @Override
    public void drawText(ShapedText shapedText, float x, float y, Color color) {
        if (shapedText == null || shapedText.text().isEmpty() || color.isTransparent()) return;
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent()) return;

        float fontSizePx = shapedText.font().size() * dpiScale;
        float scale = Math.max(1f, fontSizePx / 9.5f);
        int cr = eff.red(), cg = eff.green(), cb = eff.blue(), ca = eff.alpha();

        for (TextLine line : shapedText.lines()) {
            float baseX = (x + tx) * dpiScale;
            float baseY = (y + ty + line.yOffset()) * dpiScale + (line.height() * dpiScale - BitmapFont.GLYPH_H * scale) * 0.5f;
            String s = line.text();
            float cursorX = baseX;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                byte[] glyph = BitmapFont.glyph(c);
                for (int row = 0; row < BitmapFont.GLYPH_H; row++) {
                    int bits = glyph[row] & 0x1F;
                    if (bits == 0) continue;
                    int py0 = Math.round(baseY + row * scale);
                    int py1 = Math.max(py0 + 1, Math.round(baseY + (row + 1) * scale));
                    for (int col = 0; col < BitmapFont.GLYPH_W; col++) {
                        if ((bits & (1 << (4 - col))) != 0) {
                            int px0 = Math.round(cursorX + col * scale);
                            int px1 = Math.max(px0 + 1, Math.round(cursorX + (col + 1) * scale));
                            for (int py = py0; py < py1; py++) {
                                if (py < clip.top() || py >= clip.bottom()) continue;
                                for (int px = px0; px < px1; px++) {
                                    if (px >= clip.left() && px < clip.right()) {
                                        buffer.blendPixel(px, py, cr, cg, cb, ca);
                                    }
                                }
                            }
                        }
                    }
                }
                cursorX += FallbackTextShaper.charAdvance(c, shapedText.font()) * dpiScale;
            }
        }
    }

    private Rect toDevice(Rect r) {
        return new Rect(
                (r.x() + tx) * dpiScale,
                (r.y() + ty) * dpiScale,
                r.width() * dpiScale,
                r.height() * dpiScale
        );
    }
}
