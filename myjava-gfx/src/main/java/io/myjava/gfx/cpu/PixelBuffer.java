package io.myjava.gfx.cpu;

import io.myjava.gfx.paint.Color;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Offscreen 32-bit ARGB (0xAARRGGBB / BGRA little-endian in memory) pixel buffer.
 * Directly compatible with Windows GDI StretchDIBits 32bpp BI_RGB without channel swizzling.
 */
public final class PixelBuffer {
    private int width;
    private int height;
    private int[] pixels;

    public PixelBuffer(int width, int height) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.pixels = new int[this.width * this.height];
    }

    public int width() { return width; }
    public int height() { return height; }
    public int[] pixels() { return pixels; }

    public void resize(int newWidth, int newHeight) {
        int w = Math.max(1, newWidth);
        int h = Math.max(1, newHeight);
        if (w != this.width || h != this.height) {
            this.width = w;
            this.height = h;
            this.pixels = new int[w * h];
        }
    }

    public void clear(Color color) {
        Arrays.fill(pixels, color.argb());
    }

    public Color getPixel(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return Color.TRANSPARENT;
        }
        return new Color(pixels[y * width + x]);
    }

    public void blendPixel(int x, int y, int sr, int sg, int sb, int sa) {
        if (x < 0 || y < 0 || x >= width || y >= height || sa <= 0) return;
        int idx = y * width + x;
        if (sa >= 255) {
            pixels[idx] = (0xFF << 24) | (sr << 16) | (sg << 8) | sb;
            return;
        }
        int dst = pixels[idx];
        int dr = (dst >>> 16) & 0xFF;
        int dg = (dst >>> 8) & 0xFF;
        int db = dst & 0xFF;
        int invA = 255 - sa;
        int or = (sr * sa + dr * invA + 127) / 255;
        int og = (sg * sa + dg * invA + 127) / 255;
        int ob = (sb * sa + db * invA + 127) / 255;
        pixels[idx] = (0xFF << 24) | (or << 16) | (og << 8) | ob;
    }

    /**
     * Writes the buffer to a binary PPM (P6) image file for zero-dependency visual snapshot inspection.
     */
    public void writePpm(Path path) throws IOException {
        try (OutputStream out = Files.newOutputStream(path)) {
            String header = "P6\n" + width + " " + height + "\n255\n";
            out.write(header.getBytes(StandardCharsets.US_ASCII));
            byte[] row = new byte[width * 3];
            for (int y = 0; y < height; y++) {
                int base = y * width;
                for (int x = 0; x < width; x++) {
                    int p = pixels[base + x];
                    row[x * 3] = (byte) ((p >>> 16) & 0xFF);
                    row[x * 3 + 1] = (byte) ((p >>> 8) & 0xFF);
                    row[x * 3 + 2] = (byte) (p & 0xFF);
                }
                out.write(row);
            }
        }
    }
}
