package io.myjava.cli;

import io.myjava.gfx.canvas.Canvas;
import io.myjava.gfx.cpu.CpuRasterizer;
import io.myjava.gfx.cpu.PixelBuffer;
import io.myjava.gfx.geom.CornerRadius;
import io.myjava.gfx.geom.Rect;
import io.myjava.gfx.paint.Color;
import io.myjava.gfx.paint.LinearGradient;
import io.myjava.gfx.paint.Stroke;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import java.util.zip.Deflater;

/**
 * Pure Java zero-dependency PNG + Windows ICO icon encoder rendering the MyJava Prism-M emblem.
 */
public final class IconGenerator {
    private IconGenerator() {}

    public static void generateIco(Path icoPath, int size) throws IOException {
        byte[] png = renderLogoPng(size);
        // ICO container: 6-byte ICONDIR + 16-byte ICONDIRENTRY + PNG payload
        ByteBuffer hdr = ByteBuffer.allocate(22).order(ByteOrder.LITTLE_ENDIAN);
        hdr.putShort((short) 0); // reserved
        hdr.putShort((short) 1); // type = ICO
        hdr.putShort((short) 1); // image count = 1
        hdr.put((byte) (size >= 256 ? 0 : size)); // width (0 means 256)
        hdr.put((byte) (size >= 256 ? 0 : size)); // height
        hdr.put((byte) 0); // color palette
        hdr.put((byte) 0); // reserved
        hdr.putShort((short) 1); // color planes
        hdr.putShort((short) 32); // bits per pixel
        hdr.putInt(png.length); // PNG payload size
        hdr.putInt(22); // offset to PNG payload

        Files.createDirectories(icoPath.getParent());
        try (var out = Files.newOutputStream(icoPath)) {
            out.write(hdr.array());
            out.write(png);
        }
    }

    public static byte[] renderLogoPng(int size) throws IOException {
        CpuRasterizer rast = new CpuRasterizer(size, size);
        Canvas c = rast.beginFrame(1.0f);
        c.clear(Color.TRANSPARENT);

        float pad = size * 0.05f;
        float s = size - pad * 2f;
        Rect tile = new Rect(pad, pad, s, s);
        CornerRadius r = CornerRadius.all(s * 0.24f);
        c.fillRoundedRectGradient(tile, r, LinearGradient.diagonal(Color.hex("#FFF5F6"), Color.hex("#FFE4E8")));
        c.strokeRoundedRect(tile, r, new Stroke(Color.hex("#FECDD3"), Math.max(2f, size * 0.02f)));

        float cx = size * 0.5f;
        c.fillCircle(cx, pad + s * 0.24f, s * 0.085f, Color.hex("#FF4D6D"));

        float sw = Math.max(4f, s * 0.12f);
        Stroke leftWing = new Stroke(Color.hex("#F43F5E"), sw);
        Stroke centerWing = new Stroke(Color.hex("#E11D48"), sw);
        Stroke rightWing = new Stroke(Color.hex("#BE123C"), sw);

        float lx = pad + s * 0.27f;
        float rx = pad + s * 0.73f;
        float topY = pad + s * 0.36f;
        float midY = pad + s * 0.62f;
        float botY = pad + s * 0.76f;

        c.drawLine(lx, botY, lx, topY, leftWing);
        c.drawLine(lx, topY, cx, midY, centerWing);
        c.drawLine(cx, midY, rx, topY, rightWing);
        c.drawLine(rx, topY, rx, botY, rightWing);

        return encodePng(rast.buffer());
    }

    private static byte[] encodePng(PixelBuffer buf) throws IOException {
        int w = buf.width(), h = buf.height();
        int[] px = buf.pixels();
        byte[] raw = new byte[h * (1 + w * 4)];
        int pos = 0;
        for (int y = 0; y < h; y++) {
            raw[pos++] = 0; // filter None
            int rowBase = y * w;
            for (int x = 0; x < w; x++) {
                int argb = px[rowBase + x];
                raw[pos++] = (byte) ((argb >>> 16) & 0xFF); // R
                raw[pos++] = (byte) ((argb >>> 8) & 0xFF);  // G
                raw[pos++] = (byte) (argb & 0xFF);          // B
                raw[pos++] = (byte) ((argb >>> 24) & 0xFF); // A
            }
        }

        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        Deflater def = new Deflater(Deflater.BEST_COMPRESSION);
        def.setInput(raw);
        def.finish();
        byte[] tmp = new byte[4096];
        while (!def.finished()) {
            int n = def.deflate(tmp);
            compressed.write(tmp, 0, n);
        }
        def.end();

        ByteArrayOutputStream png = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(png);
        dos.write(new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10});

        ByteArrayOutputStream ihdr = new ByteArrayOutputStream();
        DataOutputStream ih = new DataOutputStream(ihdr);
        ih.writeInt(w);
        ih.writeInt(h);
        ih.writeByte(8); // bit depth
        ih.writeByte(6); // RGBA
        ih.writeByte(0);
        ih.writeByte(0);
        ih.writeByte(0);
        writeChunk(dos, "IHDR", ihdr.toByteArray());
        writeChunk(dos, "IDAT", compressed.toByteArray());
        writeChunk(dos, "IEND", new byte[0]);
        return png.toByteArray();
    }

    private static void writeChunk(DataOutputStream dos, String type, byte[] data) throws IOException {
        dos.writeInt(data.length);
        byte[] typeBytes = type.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        dos.write(typeBytes);
        dos.write(data);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        dos.writeInt((int) crc.getValue());
    }
}
