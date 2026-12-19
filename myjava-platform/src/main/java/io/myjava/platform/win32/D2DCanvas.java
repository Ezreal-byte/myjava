package io.myjava.platform.win32;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.BoxShadow;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;
import io.myjava.gfx.text.ShapedText;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.util.ArrayDeque;
import java.util.Deque;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Hardware-accelerated Direct2D 1.1 Canvas rendering directly onto a Direct3D 11 DXGI SwapChain backbuffer,
 * paired with DirectWrite ClearType text layout rendering.
 */
public final class D2DCanvas implements Canvas {
    // ID2D1RenderTarget vtable indices
    private static final int VT_CREATE_GRADIENT_STOPS = 9;
    private static final int VT_CREATE_LINEAR_GRADIENT_BRUSH = 10;
    private static final int VT_DRAW_LINE = 15;
    private static final int VT_DRAW_RECT = 16;
    private static final int VT_FILL_RECT = 17;
    private static final int VT_DRAW_ROUNDED_RECT = 18;
    private static final int VT_FILL_ROUNDED_RECT = 19;
    private static final int VT_DRAW_ELLIPSE = 20;
    private static final int VT_FILL_ELLIPSE = 21;
    private static final int VT_DRAW_TEXT_LAYOUT = 28;
    private static final int VT_SET_TRANSFORM = 30;
    private static final int VT_PUSH_CLIP = 45;
    private static final int VT_POP_CLIP = 46;
    private static final int VT_CLEAR = 47;

    // ID2D1SolidColorBrush vtable index
    private static final int VT_BRUSH_SET_COLOR = 8;

    private static final int D2D1_ANTIALIAS_MODE_PER_PRIMITIVE = 0;
    private static final int D2D1_DRAW_TEXT_OPTIONS_ENABLE_COLOR_FONT = 0x00000004;

    private record SavedState(float tx, float ty, int clipDepth, float opacity) {}

    private final MemorySegment dc;
    private final MemorySegment solidBrush;
    private final DirectWriteTextShaper textShaper;
    private final Arena scratch;

    // Pre-allocated scratch buffers (zero GC per draw call!)
    private final MemorySegment colorBuf;
    private final MemorySegment rectBuf;
    private final MemorySegment roundedRectBuf;
    private final MemorySegment ellipseBuf;
    private final MemorySegment matrixBuf;

    // Cached COM vtable handles
    private final MethodHandle mhBrushSetColor;
    private final MethodHandle mhClear;
    private final MethodHandle mhFillRect;
    private final MethodHandle mhDrawRect;
    private final MethodHandle mhFillRoundedRect;
    private final MethodHandle mhDrawRoundedRect;
    private final MethodHandle mhFillEllipse;
    private final MethodHandle mhDrawEllipse;
    private final MethodHandle mhDrawLine;
    private final MethodHandle mhDrawTextLayout;
    private final MethodHandle mhSetTransform;
    private final MethodHandle mhPushClip;
    private final MethodHandle mhPopClip;
    private final MethodHandle mhCreateGradientStops;
    private final MethodHandle mhCreateLinearBrush;

    private final Deque<SavedState> stateStack = new ArrayDeque<>();
    private final Deque<Float> opacityStack = new ArrayDeque<>();
    private float tx = 0f;
    private float ty = 0f;
    private int clipDepth = 0;
    private float opacity = 1f;

    public D2DCanvas(MemorySegment deviceContext, MemorySegment solidBrush, DirectWriteTextShaper textShaper, Arena scratch) {
        this.dc = deviceContext;
        this.solidBrush = solidBrush;
        this.textShaper = textShaper;
        this.scratch = scratch;

        this.colorBuf = scratch.allocate(16, 4);
        this.rectBuf = scratch.allocate(16, 4);
        this.roundedRectBuf = scratch.allocate(24, 4);
        this.ellipseBuf = scratch.allocate(16, 4);
        this.matrixBuf = scratch.allocate(24, 4);

        this.mhBrushSetColor = ComSupport.vtableHandle(solidBrush, VT_BRUSH_SET_COLOR,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
        this.mhClear = ComSupport.vtableHandle(dc, VT_CLEAR,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
        this.mhFillRect = ComSupport.vtableHandle(dc, VT_FILL_RECT,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS));
        this.mhDrawRect = ComSupport.vtableHandle(dc, VT_DRAW_RECT,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS, JAVA_FLOAT, ADDRESS));
        this.mhFillRoundedRect = ComSupport.vtableHandle(dc, VT_FILL_ROUNDED_RECT,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS));
        this.mhDrawRoundedRect = ComSupport.vtableHandle(dc, VT_DRAW_ROUNDED_RECT,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS, JAVA_FLOAT, ADDRESS));
        this.mhFillEllipse = ComSupport.vtableHandle(dc, VT_FILL_ELLIPSE,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS));
        this.mhDrawEllipse = ComSupport.vtableHandle(dc, VT_DRAW_ELLIPSE,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, ADDRESS, JAVA_FLOAT, ADDRESS));
        this.mhDrawLine = ComSupport.vtableHandle(dc, VT_DRAW_LINE,
                FunctionDescriptor.ofVoid(ADDRESS, JAVA_LONG, JAVA_LONG, ADDRESS, JAVA_FLOAT, ADDRESS));
        this.mhDrawTextLayout = ComSupport.vtableHandle(dc, VT_DRAW_TEXT_LAYOUT,
                FunctionDescriptor.ofVoid(ADDRESS, JAVA_LONG, ADDRESS, ADDRESS, JAVA_INT));
        this.mhSetTransform = ComSupport.vtableHandle(dc, VT_SET_TRANSFORM,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
        this.mhPushClip = ComSupport.vtableHandle(dc, VT_PUSH_CLIP,
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS, JAVA_INT));
        this.mhPopClip = ComSupport.vtableHandle(dc, VT_POP_CLIP,
                FunctionDescriptor.ofVoid(ADDRESS));
        this.mhCreateGradientStops = ComSupport.vtableHandle(dc, VT_CREATE_GRADIENT_STOPS,
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, ADDRESS));
        this.mhCreateLinearBrush = ComSupport.vtableHandle(dc, VT_CREATE_LINEAR_GRADIENT_BRUSH,
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS));
    }

    public void resetFrameState() {
        stateStack.clear();
        opacityStack.clear();
        while (clipDepth > 0) {
            popNativeClip();
            clipDepth--;
        }
        tx = 0f;
        ty = 0f;
        opacity = 1f;
        applyTransform();
    }

    @Override
    public void clear(Color color) {
        writeColor(color);
        try {
            mhClear.invokeExact(dc, colorBuf);
        } catch (Throwable ignored) {}
    }

    @Override
    public void save() {
        stateStack.push(new SavedState(tx, ty, clipDepth, opacity));
    }

    @Override
    public void restore() {
        if (!stateStack.isEmpty()) {
            SavedState s = stateStack.pop();
            while (clipDepth > s.clipDepth) {
                popNativeClip();
                clipDepth--;
            }
            tx = s.tx;
            ty = s.ty;
            opacity = s.opacity;
            applyTransform();
        }
    }

    @Override
    public void translate(float dx, float dy) {
        tx += dx;
        ty += dy;
        applyTransform();
    }

    @Override
    public void clipRect(Rect rect) {
        writeRect(rect);
        try {
            mhPushClip.invokeExact(dc, rectBuf, D2D1_ANTIALIAS_MODE_PER_PRIMITIVE);
            clipDepth++;
        } catch (Throwable ignored) {}
    }

    @Override
    public void clipRoundedRect(Rect rect, CornerRadius radius) {
        clipRect(rect);
    }

    @Override
    public void pushOpacity(float op) {
        opacityStack.push(opacity);
        opacity *= Math.clamp(op, 0f, 1f);
    }

    @Override
    public void popOpacity() {
        if (!opacityStack.isEmpty()) {
            opacity = opacityStack.pop();
        }
    }

    @Override
    public void fillRect(Rect rect, Color color) {
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent() || rect.isEmpty()) return;
        setBrushColor(eff);
        writeRect(rect);
        try {
            mhFillRect.invokeExact(dc, rectBuf, solidBrush);
        } catch (Throwable ignored) {}
    }

    @Override
    public void fillRectGradient(Rect rect, LinearGradient gradient) {
        fillRoundedRectGradient(rect, CornerRadius.ZERO, gradient);
    }

    @Override
    public void strokeRect(Rect rect, Stroke stroke) {
        if (!stroke.isVisible() || rect.isEmpty()) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;
        setBrushColor(eff);
        float half = stroke.width() * 0.5f;
        writeRect(new Rect(rect.x() + half, rect.y() + half,
                Math.max(0f, rect.width() - stroke.width()),
                Math.max(0f, rect.height() - stroke.width())));
        try {
            mhDrawRect.invokeExact(dc, rectBuf, solidBrush, stroke.width(), MemorySegment.NULL);
        } catch (Throwable ignored) {}
    }

    @Override
    public void fillRoundedRect(Rect rect, CornerRadius radius, Color color) {
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent() || rect.isEmpty()) return;
        if (radius.isZero()) {
            fillRect(rect, color);
            return;
        }
        setBrushColor(eff);
        writeRoundedRect(rect, radius);
        try {
            mhFillRoundedRect.invokeExact(dc, roundedRectBuf, solidBrush);
        } catch (Throwable ignored) {}
    }

    @Override
    public void fillRoundedRectGradient(Rect rect, CornerRadius radius, LinearGradient gradient) {
        if (rect.isEmpty()) return;
        try (Arena local = Arena.ofConfined()) {
            Color c0 = gradient.startColor().multiplyAlpha(opacity);
            Color c1 = gradient.endColor().multiplyAlpha(opacity);
            // 2 * D2D1_GRADIENT_STOP (20 bytes each = 40 bytes)
            MemorySegment stops = local.allocate(40, 4);
            stops.set(JAVA_FLOAT, 0, 0f);
            stops.set(JAVA_FLOAT, 4, c0.redF());
            stops.set(JAVA_FLOAT, 8, c0.greenF());
            stops.set(JAVA_FLOAT, 12, c0.blueF());
            stops.set(JAVA_FLOAT, 16, c0.alphaF());

            stops.set(JAVA_FLOAT, 20, 1f);
            stops.set(JAVA_FLOAT, 24, c1.redF());
            stops.set(JAVA_FLOAT, 28, c1.greenF());
            stops.set(JAVA_FLOAT, 32, c1.blueF());
            stops.set(JAVA_FLOAT, 36, c1.alphaF());

            MemorySegment outStops = local.allocate(ADDRESS);
            int hr1 = (int) mhCreateGradientStops.invokeExact(dc, stops, 2, 0, 0, outStops);
            if (hr1 < 0) {
                fillRoundedRect(rect, radius, gradient.startColor());
                return;
            }
            MemorySegment stopCollection = outStops.get(ADDRESS, 0);
            try {
                MemorySegment lgProps = local.allocate(16, 4);
                lgProps.set(JAVA_FLOAT, 0, rect.x() + gradient.startX() * rect.width());
                lgProps.set(JAVA_FLOAT, 4, rect.y() + gradient.startY() * rect.height());
                lgProps.set(JAVA_FLOAT, 8, rect.x() + gradient.endX() * rect.width());
                lgProps.set(JAVA_FLOAT, 12, rect.y() + gradient.endY() * rect.height());

                MemorySegment outBrush = local.allocate(ADDRESS);
                int hr2 = (int) mhCreateLinearBrush.invokeExact(dc, lgProps, MemorySegment.NULL, stopCollection, outBrush);
                if (hr2 < 0) {
                    fillRoundedRect(rect, radius, gradient.startColor());
                    return;
                }
                MemorySegment brush = outBrush.get(ADDRESS, 0);
                try {
                    if (radius.isZero()) {
                        writeRect(rect);
                        mhFillRect.invokeExact(dc, rectBuf, brush);
                    } else {
                        writeRoundedRect(rect, radius);
                        mhFillRoundedRect.invokeExact(dc, roundedRectBuf, brush);
                    }
                } finally {
                    ComSupport.release(brush);
                }
            } finally {
                ComSupport.release(stopCollection);
            }
        } catch (Throwable t) {
            fillRoundedRect(rect, radius, gradient.startColor());
        }
    }

    @Override
    public void strokeRoundedRect(Rect rect, CornerRadius radius, Stroke stroke) {
        if (!stroke.isVisible() || rect.isEmpty()) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;
        if (radius.isZero()) {
            strokeRect(rect, stroke);
            return;
        }
        setBrushColor(eff);
        float half = stroke.width() * 0.5f;
        Rect inset = new Rect(rect.x() + half, rect.y() + half,
                Math.max(0f, rect.width() - stroke.width()),
                Math.max(0f, rect.height() - stroke.width()));
        writeRoundedRect(inset, CornerRadius.all(Math.max(0f, radius.uniformOrMax() - half)));
        try {
            mhDrawRoundedRect.invokeExact(dc, roundedRectBuf, solidBrush, stroke.width(), MemorySegment.NULL);
        } catch (Throwable ignored) {}
    }

    @Override
    public void fillCircle(float cx, float cy, float radius, Color color) {
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent() || radius <= 0f) return;
        setBrushColor(eff);
        writeEllipse(cx, cy, radius, radius);
        try {
            mhFillEllipse.invokeExact(dc, ellipseBuf, solidBrush);
        } catch (Throwable ignored) {}
    }

    @Override
    public void strokeCircle(float cx, float cy, float radius, Stroke stroke) {
        if (!stroke.isVisible() || radius <= 0f) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;
        setBrushColor(eff);
        writeEllipse(cx, cy, radius, radius);
        try {
            mhDrawEllipse.invokeExact(dc, ellipseBuf, solidBrush, stroke.width(), MemorySegment.NULL);
        } catch (Throwable ignored) {}
    }

    @Override
    public void drawLine(float x1, float y1, float x2, float y2, Stroke stroke) {
        if (!stroke.isVisible()) return;
        Color eff = stroke.color().multiplyAlpha(opacity);
        if (eff.isTransparent()) return;
        setBrushColor(eff);
        try {
            mhDrawLine.invokeExact(dc, packPoint(x1, y1), packPoint(x2, y2),
                    solidBrush, stroke.width(), MemorySegment.NULL);
        } catch (Throwable ignored) {}
    }

    @Override
    public void drawShadow(Rect rect, CornerRadius radius, BoxShadow shadow) {
        if (!shadow.isVisible() || rect.isEmpty()) return;
        int layers = Math.clamp((int) Math.ceil(shadow.blurRadius() / 2.5f), 3, 7);
        float baseAlpha = shadow.color().alphaF() / layers;
        for (int i = layers; i >= 1; i--) {
            float ratio = (float) i / layers;
            float expand = shadow.spread() + shadow.blurRadius() * ratio * 0.65f;
            Rect sr = rect.translate(shadow.offsetX(), shadow.offsetY()).expand(expand);
            CornerRadius cr = CornerRadius.all(radius.uniformOrMax() + expand * 0.55f);
            fillRoundedRect(sr, cr, shadow.color().withAlpha(baseAlpha * (1.25f - ratio * 0.65f)));
        }
    }

    @Override
    public void drawText(ShapedText shapedText, float x, float y, Color color) {
        if (shapedText == null || shapedText.text().isEmpty()) return;
        Color eff = color.multiplyAlpha(opacity);
        if (eff.isTransparent()) return;

        boolean wrap = Float.isFinite(shapedText.maxWidth()) && shapedText.maxWidth() > 0f && shapedText.maxWidth() < 1_000_000f;
        MemorySegment layout = textShaper.createTextLayout(
                shapedText.text(), shapedText.font(), shapedText.maxWidth(), shapedText.align(), wrap);
        try {
            setBrushColor(eff);
            mhDrawTextLayout.invokeExact(dc, packPoint(x, y), layout, solidBrush, D2D1_DRAW_TEXT_OPTIONS_ENABLE_COLOR_FONT);
        } catch (Throwable ignored) {
        } finally {
            ComSupport.release(layout);
        }
    }

    private void popNativeClip() {
        try {
            mhPopClip.invokeExact(dc);
        } catch (Throwable ignored) {}
    }

    private void applyTransform() {
        matrixBuf.set(JAVA_FLOAT, 0, 1f);
        matrixBuf.set(JAVA_FLOAT, 4, 0f);
        matrixBuf.set(JAVA_FLOAT, 8, 0f);
        matrixBuf.set(JAVA_FLOAT, 12, 1f);
        matrixBuf.set(JAVA_FLOAT, 16, tx);
        matrixBuf.set(JAVA_FLOAT, 20, ty);
        try {
            mhSetTransform.invokeExact(dc, matrixBuf);
        } catch (Throwable ignored) {}
    }

    private void setBrushColor(Color c) {
        writeColor(c);
        try {
            mhBrushSetColor.invokeExact(solidBrush, colorBuf);
        } catch (Throwable ignored) {}
    }

    private void writeColor(Color c) {
        colorBuf.set(JAVA_FLOAT, 0, c.redF());
        colorBuf.set(JAVA_FLOAT, 4, c.greenF());
        colorBuf.set(JAVA_FLOAT, 8, c.blueF());
        colorBuf.set(JAVA_FLOAT, 12, c.alphaF());
    }

    private void writeRect(Rect r) {
        rectBuf.set(JAVA_FLOAT, 0, r.left());
        rectBuf.set(JAVA_FLOAT, 4, r.top());
        rectBuf.set(JAVA_FLOAT, 8, r.right());
        rectBuf.set(JAVA_FLOAT, 12, r.bottom());
    }

    private void writeRoundedRect(Rect r, CornerRadius cr) {
        float rad = Math.min(cr.uniformOrMax(), Math.min(r.width(), r.height()) * 0.5f);
        roundedRectBuf.set(JAVA_FLOAT, 0, r.left());
        roundedRectBuf.set(JAVA_FLOAT, 4, r.top());
        roundedRectBuf.set(JAVA_FLOAT, 8, r.right());
        roundedRectBuf.set(JAVA_FLOAT, 12, r.bottom());
        roundedRectBuf.set(JAVA_FLOAT, 16, rad);
        roundedRectBuf.set(JAVA_FLOAT, 20, rad);
    }

    private void writeEllipse(float cx, float cy, float rx, float ry) {
        ellipseBuf.set(JAVA_FLOAT, 0, cx);
        ellipseBuf.set(JAVA_FLOAT, 4, cy);
        ellipseBuf.set(JAVA_FLOAT, 8, rx);
        ellipseBuf.set(JAVA_FLOAT, 12, ry);
    }

    private static long packPoint(float x, float y) {
        return (Float.floatToRawIntBits(x) & 0xFFFFFFFFL)
                | (((long) Float.floatToRawIntBits(y)) << 32);
    }
}
