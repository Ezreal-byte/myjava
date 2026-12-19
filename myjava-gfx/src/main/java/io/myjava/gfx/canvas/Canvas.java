package io.myjava.gfx.canvas;

import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;

/**
 * Backend-agnostic 2D vector & text drawing canvas.
 * Implemented by GPU backends (Direct2D on D3D11, future Metal/Vulkan), CPU rasterizer, and RecordingCanvas.
 */
public interface Canvas {
    void clear(Color color);

    void save();
    void restore();

    void translate(float dx, float dy);
    void clipRect(Rect rect);
    void clipRoundedRect(Rect rect, CornerRadius radius);
    void pushOpacity(float opacity);
    void popOpacity();

    void fillRect(Rect rect, Color color);
    void fillRectGradient(Rect rect, LinearGradient gradient);
    void strokeRect(Rect rect, Stroke stroke);

    void fillRoundedRect(Rect rect, CornerRadius radius, Color color);
    void fillRoundedRectGradient(Rect rect, CornerRadius radius, LinearGradient gradient);
    void strokeRoundedRect(Rect rect, CornerRadius radius, Stroke stroke);

    void fillCircle(float cx, float cy, float radius, Color color);
    void strokeCircle(float cx, float cy, float radius, Stroke stroke);

    void drawLine(float x1, float y1, float x2, float y2, Stroke stroke);
    void drawShadow(Rect rect, CornerRadius radius, BoxShadow shadow);

    void drawText(ShapedText shapedText, float x, float y, Color color);
}
