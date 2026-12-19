package io.myjava.gfx.canvas;

import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;

import java.util.ArrayList;
import java.util.List;

public final class RecordingCanvas implements Canvas {
    private final List<DrawOp> ops = new ArrayList<>();

    public DisplayList finish() {
        return new DisplayList(ops);
    }

    public void reset() {
        ops.clear();
    }

    @Override public void clear(Color color) { ops.add(new DrawOp.Clear(color)); }
    @Override public void save() { ops.add(new DrawOp.Save()); }
    @Override public void restore() { ops.add(new DrawOp.Restore()); }
    @Override public void translate(float dx, float dy) { ops.add(new DrawOp.Translate(dx, dy)); }
    @Override public void clipRect(Rect rect) { ops.add(new DrawOp.ClipRect(rect)); }
    @Override public void clipRoundedRect(Rect rect, CornerRadius radius) { ops.add(new DrawOp.ClipRoundedRect(rect, radius)); }
    @Override public void pushOpacity(float opacity) { ops.add(new DrawOp.PushOpacity(opacity)); }
    @Override public void popOpacity() { ops.add(new DrawOp.PopOpacity()); }
    @Override public void fillRect(Rect rect, Color color) { ops.add(new DrawOp.FillRect(rect, color)); }
    @Override public void fillRectGradient(Rect rect, LinearGradient gradient) { ops.add(new DrawOp.FillRectGradient(rect, gradient)); }
    @Override public void strokeRect(Rect rect, Stroke stroke) { ops.add(new DrawOp.StrokeRect(rect, stroke)); }
    @Override public void fillRoundedRect(Rect rect, CornerRadius radius, Color color) { ops.add(new DrawOp.FillRoundedRect(rect, radius, color)); }
    @Override public void fillRoundedRectGradient(Rect rect, CornerRadius radius, LinearGradient gradient) { ops.add(new DrawOp.FillRoundedRectGradient(rect, radius, gradient)); }
    @Override public void strokeRoundedRect(Rect rect, CornerRadius radius, Stroke stroke) { ops.add(new DrawOp.StrokeRoundedRect(rect, radius, stroke)); }
    @Override public void fillCircle(float cx, float cy, float radius, Color color) { ops.add(new DrawOp.FillCircle(cx, cy, radius, color)); }
    @Override public void strokeCircle(float cx, float cy, float radius, Stroke stroke) { ops.add(new DrawOp.StrokeCircle(cx, cy, radius, stroke)); }
    @Override public void drawLine(float x1, float y1, float x2, float y2, Stroke stroke) { ops.add(new DrawOp.DrawLine(x1, y1, x2, y2, stroke)); }
    @Override public void drawShadow(Rect rect, CornerRadius radius, BoxShadow shadow) { ops.add(new DrawOp.DrawShadow(rect, radius, shadow)); }
    @Override public void drawText(ShapedText shapedText, float x, float y, Color color) { ops.add(new DrawOp.DrawText(shapedText, x, y, color)); }
}
