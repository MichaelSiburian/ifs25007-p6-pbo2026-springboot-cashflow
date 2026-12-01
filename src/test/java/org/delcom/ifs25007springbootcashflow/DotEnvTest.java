package org.delcom.ifs25007springbootcashflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DotEnvTest {

    private static final String[] KEYS = {"CF_PLAIN", "CF_DQ", "CF_SQ", "CF_MIX", "CF_ONE", "CF_EMPTY", "CF_KEEP", "PATH"};

    @AfterEach
    void cleanUp() {
        for (String key : KEYS) {
            if (!"PATH".equals(key)) {
                System.clearProperty(key);
            }
        }
    }

    @Test
    void loadsKeysAndSkipsInvalidLines() throws Exception {
        Path file = Files.createTempFile("cashflow", ".env");
        Files.writeString(file, String.join("\n",
                "# komentar",
                "",
                "tanpa-pemisah",
                "=nilai-tanpa-kunci",
                "  CF_PLAIN = nilai biasa  ",
                "CF_DQ=\"dengan spasi\"",
                "CF_SQ='tunggal'",
                "CF_MIX=\"tidak sama'",
                "CF_ONE=\"",
                "CF_EMPTY=\"\"",
                "CF_KEEP=dari-file",
                "PATH=/seharusnya-diabaikan"));
        System.setProperty("CF_KEEP", "sudah-ada");
        DotEnv.load(file);
        assertEquals("nilai biasa", System.getProperty("CF_PLAIN"));
        assertEquals("dengan spasi", System.getProperty("CF_DQ"));
        assertEquals("tunggal", System.getProperty("CF_SQ"));
        assertEquals("\"tidak sama'", System.getProperty("CF_MIX"));
        assertEquals("\"", System.getProperty("CF_ONE"));
        assertEquals("", System.getProperty("CF_EMPTY"));
        assertEquals("sudah-ada", System.getProperty("CF_KEEP"));
        assertNull(System.getProperty("PATH"));
    }

    @Test
    void missingFileIsIgnored() throws Exception {
        DotEnv.load(Path.of("tidak-ada-" + System.nanoTime() + ".env"));
    }

    @Test
    void defaultLoadDoesNotFail() {
        assertDoesNotThrow(() -> { DotEnv.load(); });
    }

    @Test
    void unquoteHandlesShortValues() {
        assertEquals("a", DotEnv.unquote("a"));
        assertEquals("", DotEnv.unquote(""));
    }
}
