package org.delcom.jeckspringbootulos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    @Test
    void constructorThrows() throws Exception {
        Constructor<DotEnv> constructor = DotEnv.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        InvocationTargetException thrown = assertThrows(InvocationTargetException.class, constructor::newInstance);
        assertTrue(thrown.getCause() instanceof IllegalStateException);
    }

    @Test
    void loadMissingFileIsNoOp(@TempDir Path tempDir) {
        DotEnv.load(tempDir.resolve("missing.env"));
        assertTrue(true);
    }

    @Test
    void loadDefaultPathWhenMissing() {
        DotEnv.load();
    }

    @Test
    void loadReadsFile(@TempDir Path tempDir) throws IOException {
        Path env = tempDir.resolve(".env");
        Files.writeString(env, "TEST_ULOS_KEY=from-file\n");
        DotEnv.load(env);
        assertEquals("from-file", System.getProperty("TEST_ULOS_KEY"));
        System.clearProperty("TEST_ULOS_KEY");
    }

    @Test
    void loadDirectoryThrows(@TempDir Path tempDir) {
        assertThrows(IllegalStateException.class, () -> DotEnv.load(tempDir));
    }

    @Test
    void applyParsesLines() {
        DotEnv.apply(List.of(
                "",
                "   ",
                "# comment",
                "=no-key",
                "NOVALUE",
                "DOUBLE=\"quoted\"",
                "SINGLE='quoted'",
                "PLAIN=value",
                "SHORT=x"));
        assertEquals("quoted", System.getProperty("DOUBLE"));
        assertEquals("quoted", System.getProperty("SINGLE"));
        assertEquals("value", System.getProperty("PLAIN"));
        assertEquals("x", System.getProperty("SHORT"));
        System.clearProperty("DOUBLE");
        System.clearProperty("SINGLE");
        System.clearProperty("PLAIN");
        System.clearProperty("SHORT");
    }

    @Test
    void stripQuotesLeavesUnmatched() {
        assertEquals("\"x", DotEnv.stripQuotes("\"x"));
        assertEquals("'x", DotEnv.stripQuotes("'x"));
        assertEquals("", DotEnv.stripQuotes(""));
        assertNull(null);
    }
}
