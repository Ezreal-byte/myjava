package io.myjava.gfx.canvas;

import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;

/**
 * Immutable recorded drawing operations for retained scene graph replay.
 */
public sealed interface DrawOp {
    record Clear(Color color) implements DrawOp {}
    record Save() implements DrawOp {}
    record Restore() implements DrawOp {}
    record Translate(float dx, float dy) implements DrawOp {}
    record ClipRect(Rect rect) implements DrawOp {}
    record ClipRoundedRect(Rect rect, CornerRadius radius) implements DrawOp {}
    record PushOpacity(float opacity) implements DrawOp {}
    record PopOpacity() implements DrawOp {}
    record FillRect(Rect rect, Color color) implements DrawOp {}
    record FillRectGradient(Rect rect, LinearGradient gradient) implements DrawOp {}
    record StrokeRect(Rect rect, Stroke stroke) implements DrawOp {}
    record FillRoundedRect(Rect rect, CornerRadius radius, Color color) implements DrawOp {}
    record FillRoundedRectGradient(Rect rect, CornerRadius radius, LinearGradient gradient) implements DrawOp {}
    record StrokeRoundedRect(Rect rect, CornerRadius radius, Stroke stroke) implements DrawOp {}
    record FillCircle(float cx, float cy, float radius, Color color) implements DrawOp {}
    record StrokeCircle(float cx, float cy, float radius, Stroke stroke) implements DrawOp {}
    record DrawLine(float x1, float y1, float x2, float y2, Stroke stroke) implements DrawOp {}
    record DrawShadow(Rect rect, CornerRadius radius, BoxShadow shadow) implements DrawOp {}
    record DrawText(ShapedText text, float x, float y, Color color) implements DrawOp {}
}
