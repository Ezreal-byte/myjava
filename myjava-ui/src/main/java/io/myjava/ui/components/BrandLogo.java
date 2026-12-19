package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;

/**
 * Native vector brand mark for MyJava (faceted crimson-rose Prism-M + floating spark diamond),
 * matching {@code website/assets/logo.svg}.
 */
public final class BrandLogo extends UiNode {
    private final float size;

    public BrandLogo(float size) {
        this.size = Math.max(20f, size);
        width(this.size);
        height(this.size);
    }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(size), constraints.clampHeight(size));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        Rect b = bounds();
        float s = Math.min(b.width(), b.height());
        float ox = b.x() + (b.width() - s) * 0.5f;
        float oy = b.y() + (b.height() - s) * 0.5f;
        Rect tile = new Rect(ox, oy, s, s);
        CornerRadius r = CornerRadius.all(s * 0.24f);

        boolean dark = ctx.theme().isDark();
        LinearGradient tileGrad = dark
                ? LinearGradient.diagonal(Color.hex("#3B1323"), Color.hex("#24122B"))
                : LinearGradient.diagonal(Color.hex("#FFF5F6"), Color.hex("#FFE4E8"));
        Color borderCol = dark ? Color.hex("#9F123988") : Color.hex("#FECDD3");
        canvas.fillRoundedRectGradient(tile, r, tileGrad);
        canvas.strokeRoundedRect(tile, r, new Stroke(borderCol, 1f));

        // Top spark dot/diamond
        float cx = ox + s * 0.50f;
        canvas.fillCircle(cx, oy + s * 0.25f, s * 0.082f, Color.hex("#FF4D6D"));

        // Faceted geometric M wings (crisp anti-aliased strokes)
        float sw = Math.max(2.2f, s * 0.115f);
        Stroke leftWing = new Stroke(Color.hex("#F43F5E"), sw);
        Stroke rightWing = new Stroke(Color.hex("#BE123C"), sw);
        Stroke centerAccent = new Stroke(Color.hex("#E11D48"), sw);

        float lx = ox + s * 0.27f;
        float rx = ox + s * 0.73f;
        float topY = oy + s * 0.36f;
        float midY = oy + s * 0.62f;
        float botY = oy + s * 0.76f;

        // Left vertical + diagonal
        canvas.drawLine(lx, botY, lx, topY, leftWing);
        canvas.drawLine(lx, topY, cx, midY, centerAccent);
        // Right diagonal + vertical
        canvas.drawLine(cx, midY, rx, topY, rightWing);
        canvas.drawLine(rx, topY, rx, botY, rightWing);
    }

    @Override public A11yRole a11yRole() { return A11yRole.GROUP; }
    @Override public String a11yName() { return "MyJava Logo"; }
}
