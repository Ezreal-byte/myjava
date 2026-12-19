package io.myjava.ui.components;

import io.myjava.a11y.A11yRole;
import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.Size;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.text.FontSpec;
import io.myjava.gfx.text.ShapedText;
import io.myjava.gfx.text.TextAlign;
import io.myjava.ui.core.UiContext;
import io.myjava.ui.core.UiNode;
import io.myjava.ui.layout.LayoutConstraints;
import io.myjava.ui.theme.Theme;

import java.util.function.Function;
import java.util.function.Supplier;

public final class Text extends UiNode {
    private final Supplier<String> textSupplier;
    private Function<Theme, FontSpec> fontFn = Theme::fontBody;
    private Function<Theme, Color> colorFn = Theme::textPrimary;
    private TextAlign align = TextAlign.LEFT;
    private boolean wrap = true;

    private String lastText = "";
    private ShapedText lastShaped;

    public Text(String staticText) {
        this(() -> staticText);
    }

    public Text(Supplier<String> textSupplier) {
        this.textSupplier = textSupplier;
    }

    public Text title()   { this.fontFn = Theme::fontTitle; return this; }
    public Text heading() { this.fontFn = Theme::fontHeading; return this; }
    public Text small()   { this.fontFn = Theme::fontSmall; return this; }
    public Text mono()    { this.fontFn = Theme::fontMono; return this; }
    public Text bold()    { Function<Theme, FontSpec> prev = this.fontFn; this.fontFn = t -> prev.apply(t).withWeight(FontSpec.WEIGHT_BOLD); return this; }
    public Text semibold(){ Function<Theme, FontSpec> prev = this.fontFn; this.fontFn = t -> prev.apply(t).withWeight(FontSpec.WEIGHT_SEMIBOLD); return this; }
    public Text size(float sp) { Function<Theme, FontSpec> prev = this.fontFn; this.fontFn = t -> prev.apply(t).withSize(sp); return this; }

    public Text muted()     { this.colorFn = Theme::textMuted; return this; }
    public Text secondary() { this.colorFn = Theme::textSecondary; return this; }
    public Text primary()   { this.colorFn = Theme::primary; return this; }
    public Text success()   { this.colorFn = Theme::success; return this; }
    public Text danger()    { this.colorFn = Theme::danger; return this; }
    public Text color(Color c) { this.colorFn = _ -> c; return this; }
    public Text color(Function<Theme, Color> fn) { this.colorFn = fn; return this; }
    public Text align(TextAlign align) { this.align = align; return this; }
    public Text wrap(boolean wrap) { this.wrap = wrap; return this; }

    @Override public Text id(String testId) { super.id(testId); return this; }

    @Override
    public Size measure(LayoutConstraints constraints, UiContext ctx) {
        String s = textSupplier.get();
        this.lastText = s == null ? "" : s;
        FontSpec font = fontFn.apply(ctx.theme());
        float maxW = wrap ? constraints.maxWidth() : Float.POSITIVE_INFINITY;
        this.lastShaped = ctx.textShaper().shape(lastText, font, maxW, align);
        float w = constraints.clampWidth(layout.resolveWidth(constraints.maxWidth(), lastShaped.width()));
        float h = constraints.clampHeight(layout.resolveHeight(constraints.maxHeight(), lastShaped.height()));
        return new Size(w, h);
    }

    @Override
    public void paint(Canvas canvas, UiContext ctx) {
        String s = textSupplier.get();
        this.lastText = s == null ? "" : s;
        FontSpec font = fontFn.apply(ctx.theme());
        float maxW = wrap ? Math.max(1f, bounds().width()) : Float.POSITIVE_INFINITY;
        ShapedText st = ctx.textShaper().shape(lastText, font, maxW, align);
        this.lastShaped = st;
        float x = bounds().x();
        if (align == TextAlign.CENTER) {
            x = bounds().x() + Math.max(0f, (bounds().width() - st.width()) * 0.5f);
        } else if (align == TextAlign.RIGHT) {
            x = bounds().right() - st.width();
        }
        canvas.drawText(st, x, bounds().y(), colorFn.apply(ctx.theme()));
    }

    @Override public A11yRole a11yRole() { return A11yRole.TEXT; }
    @Override public String a11yName() { return lastText; }
}
