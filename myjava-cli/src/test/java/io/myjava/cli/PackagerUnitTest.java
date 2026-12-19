package io.myjava.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PackagerUnitTest {

    @Test
    void iconGeneratorProducesValidWindowsPngIco(@TempDir Path tmp) throws Exception {
        Path ico = tmp.resolve("myjava.ico");
        IconGenerator.generateIco(ico, 128);
        assertTrue(Files.exists(ico));
        byte[] bytes = Files.readAllBytes(ico);
        assertTrue(bytes.length > 500, "ICO payload should contain rendered PNG data");
        // ICONDIR header: 00 00 01 00 01 00
        assertEquals(0, bytes[0]);
        assertEquals(0, bytes[1]);
        assertEquals(1, bytes[2]);
        assertEquals(0, bytes[3]);
        assertEquals(1, bytes[4]);
        // PNG magic at offset 22 (6-byte header + 16-byte entry)
        assertEquals((byte) 0x89, bytes[22]);
        assertEquals((byte) 'P', bytes[23]);
        assertEquals((byte) 'N', bytes[24]);
        assertEquals((byte) 'G', bytes[25]);
    }
}
