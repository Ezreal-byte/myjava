package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

public final class Avatar extends UiNode {
    public enum Status { NONE, ONLINE, BUSY, AWAY }

    private final String initials;
    private float size = 40f;
    private Color bgColor;
    private Status status = Status.NONE;

    public Avatar(String initials) {
        this.initials = initials == null ? "?" : initials;
    }

    public Avatar size(float px) { this.size = Math.max(24f, px); return this; }
    public Avatar color(Color c) { this.bgColor = c; return this; }
    public Avatar status(Status s) { this.status = s == null ? Status.NONE : s; return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(size), constraints.clampHeight(size));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Rect b = bounds();
        float d = Math.min(b.width(), b.height());
        Rect circle = new Rect(b.x(), b.y(), d, d);
        Color base = bgColor != null ? bgColor : ctx.theme().primary();
        canvas.fillRoundedRectGradient(circle, CornerRadius.all(d * 0.5f),
                LinearGradient.diagonal(base.lighten(0.14f), base.darken(0.10f)));

        FontSpec font = FontSpec.of(d * 0.38f, FontSpec.WEIGHT_BOLD);
        ShapedText st = ctx.textShaper().shape(initials, font, Float.POSITIVE_INFINITY, TextAlign.LEFT);
        canvas.drawText(st, circle.x() + (d - st.width()) * 0.5f, circle.y() + (d - st.height()) * 0.5f, Color.WHITE);

        if (status != Status.NONE) {
            Color dot = switch (status) {
                case ONLINE -> ctx.theme().success();
                case BUSY -> ctx.theme().danger();
                case AWAY -> ctx.theme().warning();
                default -> Color.TRANSPARENT;
            };
            float dotR = Math.max(4f, d * 0.14f);
            float dx = circle.right() - dotR;
            float dy = circle.bottom() - dotR;
            canvas.fillCircle(dx, dy, dotR + 1.5f, ctx.theme().surface());
            canvas.fillCircle(dx, dy, dotR, dot);
            canvas.strokeCircle(dx, dy, dotR, new Stroke(ctx.theme().surface(), 1f));
        }
    }

    @Override public A11yRole a11yRole() { return A11yRole.GROUP; }
    @Override public String a11yName() { return "Avatar " + initials; }
}
