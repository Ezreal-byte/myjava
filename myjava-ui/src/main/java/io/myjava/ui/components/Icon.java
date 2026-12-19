package io.myjava.ui.components;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.Stroke;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.function.Function;

/**
 * Pure vector built-in icon library drawn directly via {@link Canvas} primitives (zero font/image dependencies).
 */
public final class Icon extends UiNode {
    public enum Kind {
        CHECK, CLOSE, SEARCH, PLUS, MINUS,
        CHEVRON_RIGHT, CHEVRON_DOWN, CHEVRON_LEFT,
        INFO, WARNING, ERROR, STAR,
        HOME, SETTINGS, BELL, USER,
        FOLDER, FILE, SUN, MOON, COPY, MENU
    }

    private final Kind kind;
    private float size = 18f;
    private Function<Theme, Color> colorFn = Theme::textSecondary;

    public Icon(Kind kind) {
        this.kind = kind;
    }

    public Icon(Kind kind, float size) {
        this.kind = kind;
        this.size = Math.max(10f, size);
    }

    public Icon size(float px) { this.size = Math.max(10f, px); return this; }
    public Icon color(Color c) { this.colorFn = _ -> c; return this; }
    public Icon color(Function<Theme, Color> fn) { this.colorFn = fn; return this; }
    public Icon primary() { this.colorFn = Theme::primary; return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        return new Size(constraints.clampWidth(size), constraints.clampHeight(size));
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        drawIcon(canvas, kind, bounds(), colorFn.apply(ctx.theme()));
    }

    public static void drawIcon(Canvas c, Kind kind, Rect b, Color color) {
        float s = Math.min(b.width(), b.height());
        float cx = b.centerX();
        float cy = b.centerY();
        float r = s * 0.38f;
        float sw = Math.max(1.5f, s * 0.105f);
        Stroke st = new Stroke(color, sw);

        switch (kind) {
            case CHECK -> {
                c.drawLine(cx - r * 0.85f, cy, cx - r * 0.2f, cy + r * 0.65f, st);
                c.drawLine(cx - r * 0.2f, cy + r * 0.65f, cx + r * 0.9f, cy - r * 0.65f, st);
            }
            case CLOSE -> {
                c.drawLine(cx - r * 0.7f, cy - r * 0.7f, cx + r * 0.7f, cy + r * 0.7f, st);
                c.drawLine(cx + r * 0.7f, cy - r * 0.7f, cx - r * 0.7f, cy + r * 0.7f, st);
            }
            case PLUS -> {
                c.drawLine(cx - r * 0.8f, cy, cx + r * 0.8f, cy, st);
                c.drawLine(cx, cy - r * 0.8f, cx, cy + r * 0.8f, st);
            }
            case MINUS -> c.drawLine(cx - r * 0.8f, cy, cx + r * 0.8f, cy, st);
            case SEARCH -> {
                c.strokeCircle(cx - r * 0.18f, cy - r * 0.18f, r * 0.68f, st);
                c.drawLine(cx + r * 0.32f, cy + r * 0.32f, cx + r * 0.92f, cy + r * 0.92f, st);
            }
            case CHEVRON_RIGHT -> {
                c.drawLine(cx - r * 0.3f, cy - r * 0.65f, cx + r * 0.4f, cy, st);
                c.drawLine(cx + r * 0.4f, cy, cx - r * 0.3f, cy + r * 0.65f, st);
            }
            case CHEVRON_LEFT -> {
                c.drawLine(cx + r * 0.3f, cy - r * 0.65f, cx - r * 0.4f, cy, st);
                c.drawLine(cx - r * 0.4f, cy, cx + r * 0.3f, cy + r * 0.65f, st);
            }
            case CHEVRON_DOWN -> {
                c.drawLine(cx - r * 0.65f, cy - r * 0.25f, cx, cy + r * 0.4f, st);
                c.drawLine(cx, cy + r * 0.4f, cx + r * 0.65f, cy - r * 0.25f, st);
            }
            case INFO -> {
                c.strokeCircle(cx, cy, r, st);
                c.fillCircle(cx, cy - r * 0.42f, sw * 0.65f, color);
                c.drawLine(cx, cy - r * 0.08f, cx, cy + r * 0.50f, st);
            }
            case WARNING -> {
                c.drawLine(cx, cy - r, cx + r, cy + r * 0.85f, st);
                c.drawLine(cx + r, cy + r * 0.85f, cx - r, cy + r * 0.85f, st);
                c.drawLine(cx - r, cy + r * 0.85f, cx, cy - r, st);
                c.drawLine(cx, cy - r * 0.28f, cx, cy + r * 0.25f, st);
                c.fillCircle(cx, cy + r * 0.55f, sw * 0.55f, color);
            }
            case ERROR -> {
                c.strokeCircle(cx, cy, r, st);
                c.drawLine(cx - r * 0.45f, cy - r * 0.45f, cx + r * 0.45f, cy + r * 0.45f, st);
                c.drawLine(cx + r * 0.45f, cy - r * 0.45f, cx - r * 0.45f, cy + r * 0.45f, st);
            }
            case STAR -> {
                c.drawLine(cx, cy - r, cx + r * 0.72f, cy + r * 0.85f, st);
                c.drawLine(cx + r * 0.72f, cy + r * 0.85f, cx - r * 0.92f, cy - r * 0.22f, st);
                c.drawLine(cx - r * 0.92f, cy - r * 0.22f, cx + r * 0.92f, cy - r * 0.22f, st);
                c.drawLine(cx + r * 0.92f, cy - r * 0.22f, cx - r * 0.72f, cy + r * 0.85f, st);
                c.drawLine(cx - r * 0.72f, cy + r * 0.85f, cx, cy - r, st);
            }
            case HOME -> {
                c.drawLine(cx - r, cy, cx, cy - r * 0.9f, st);
                c.drawLine(cx, cy - r * 0.9f, cx + r, cy, st);
                c.strokeRoundedRect(new Rect(cx - r * 0.7f, cy - r * 0.05f, r * 1.4f, r * 1.0f), CornerRadius.all(1.5f), st);
            }
            case SETTINGS -> {
                c.strokeCircle(cx, cy, r * 0.45f, st);
                c.strokeCircle(cx, cy, r * 0.92f, new Stroke(color.withAlpha(0.55f), sw * 0.85f));
            }
            case BELL -> {
                c.strokeRoundedRect(new Rect(cx - r * 0.65f, cy - r * 0.75f, r * 1.3f, r * 1.25f), CornerRadius.top(r * 0.65f), st);
                c.drawLine(cx - r * 0.9f, cy + r * 0.55f, cx + r * 0.9f, cy + r * 0.55f, st);
                c.fillCircle(cx, cy + r * 0.85f, sw * 0.75f, color);
            }
            case USER -> {
                c.strokeCircle(cx, cy - r * 0.42f, r * 0.42f, st);
                c.strokeRoundedRect(new Rect(cx - r * 0.78f, cy + r * 0.15f, r * 1.56f, r * 0.78f), CornerRadius.top(r * 0.65f), st);
            }
            case FOLDER -> {
                c.strokeRoundedRect(new Rect(cx - r, cy - r * 0.45f, r * 2f, r * 1.35f), CornerRadius.all(2.5f), st);
                c.drawLine(cx - r, cy - r * 0.45f, cx - r * 0.35f, cy - r * 0.85f, st);
                c.drawLine(cx - r * 0.35f, cy - r * 0.85f, cx + r * 0.1f, cy - r * 0.45f, st);
            }
            case FILE -> {
                c.strokeRoundedRect(new Rect(cx - r * 0.72f, cy - r * 0.92f, r * 1.44f, r * 1.84f), CornerRadius.all(2f), st);
                c.drawLine(cx - r * 0.36f, cy - r * 0.15f, cx + r * 0.36f, cy - r * 0.15f, st);
                c.drawLine(cx - r * 0.36f, cy + r * 0.35f, cx + r * 0.36f, cy + r * 0.35f, st);
            }
            case SUN -> {
                c.strokeCircle(cx, cy, r * 0.48f, st);
                c.drawLine(cx, cy - r, cx, cy - r * 0.78f, st);
                c.drawLine(cx, cy + r * 0.78f, cx, cy + r, st);
                c.drawLine(cx - r, cy, cx - r * 0.78f, cy, st);
                c.drawLine(cx + r * 0.78f, cy, cx + r, cy, st);
            }
            case MOON -> {
                c.strokeCircle(cx, cy, r * 0.82f, st);
                c.fillCircle(cx + r * 0.32f, cy - r * 0.25f, r * 0.48f, color.withAlpha(0.22f));
            }
            case COPY -> {
                c.strokeRoundedRect(new Rect(cx - r * 0.35f, cy - r * 0.35f, r * 1.15f, r * 1.25f), CornerRadius.all(2f), st);
                c.strokeRoundedRect(new Rect(cx - r * 0.85f, cy - r * 0.85f, r * 1.15f, r * 1.25f), CornerRadius.all(2f), st);
            }
            case MENU -> {
                c.drawLine(cx - r * 0.85f, cy - r * 0.55f, cx + r * 0.85f, cy - r * 0.55f, st);
                c.drawLine(cx - r * 0.85f, cy, cx + r * 0.85f, cy, st);
                c.drawLine(cx - r * 0.85f, cy + r * 0.55f, cx + r * 0.85f, cy + r * 0.55f, st);
            }
        }
    }
}
