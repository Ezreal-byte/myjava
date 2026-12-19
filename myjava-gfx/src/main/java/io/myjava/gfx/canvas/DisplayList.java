package io.myjava.gfx.canvas;

import java.util.List;

/**
 * Retained immutable display list of {@link DrawOp}s.
 */
public final class DisplayList {
    public static final DisplayList EMPTY = new DisplayList(List.of());

    private final List<DrawOp> ops;

    public DisplayList(List<DrawOp> ops) {
        this.ops = List.copyOf(ops);
    }

    public List<DrawOp> ops() {
        return ops;
    }

    public boolean isEmpty() {
        return ops.isEmpty();
    }

    public void replay(Canvas canvas) {
        for (DrawOp op : ops) {
            switch (op) {
                case DrawOp.Clear c -> canvas.clear(c.color());
                case DrawOp.Save _ -> canvas.save();
                case DrawOp.Restore _ -> canvas.restore();
                case DrawOp.Translate t -> canvas.translate(t.dx(), t.dy());
                case DrawOp.ClipRect c -> canvas.clipRect(c.rect());
                case DrawOp.ClipRoundedRect c -> canvas.clipRoundedRect(c.rect(), c.radius());
                case DrawOp.PushOpacity o -> canvas.pushOpacity(o.opacity());
                case DrawOp.PopOpacity _ -> canvas.popOpacity();
                case DrawOp.FillRect f -> canvas.fillRect(f.rect(), f.color());
                case DrawOp.FillRectGradient f -> canvas.fillRectGradient(f.rect(), f.gradient());
                case DrawOp.StrokeRect s -> canvas.strokeRect(s.rect(), s.stroke());
                case DrawOp.FillRoundedRect f -> canvas.fillRoundedRect(f.rect(), f.radius(), f.color());
                case DrawOp.FillRoundedRectGradient f -> canvas.fillRoundedRectGradient(f.rect(), f.radius(), f.gradient());
                case DrawOp.StrokeRoundedRect s -> canvas.strokeRoundedRect(s.rect(), s.radius(), s.stroke());
                case DrawOp.FillCircle f -> canvas.fillCircle(f.cx(), f.cy(), f.radius(), f.color());
                case DrawOp.StrokeCircle s -> canvas.strokeCircle(s.cx(), s.cy(), s.radius(), s.stroke());
                case DrawOp.DrawLine l -> canvas.drawLine(l.x1(), l.y1(), l.x2(), l.y2(), l.stroke());
                case DrawOp.DrawShadow s -> canvas.drawShadow(s.rect(), s.radius(), s.shadow());
                case DrawOp.DrawText t -> canvas.drawText(t.text(), t.x(), t.y(), t.color());
            }
        }
    }
}
