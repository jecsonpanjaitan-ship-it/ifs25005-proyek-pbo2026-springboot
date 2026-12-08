package org.delcom.jeckspringbootulos.adapter.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalFileStorageTest {

    @Test
    void storesAllowedImage(@TempDir Path dir) throws IOException {
        LocalFileStorage storage = new LocalFileStorage(dir.resolve("nested"));
        byte[] data = {1, 2, 3};
        String path = storage.store("Foto.PNG", data);
        assertTrue(path.startsWith("/uploads/") && path.endsWith(".png"));
        assertArrayEquals(data, Files.readAllBytes(dir.resolve("nested").resolve(path.substring("/uploads/".length()))));
    }

    @Test
    void rejectsBadInput(@TempDir Path dir) {
        LocalFileStorage storage = new LocalFileStorage(dir);
        assertThrows(ValidationException.class, () -> storage.store("virus.exe", new byte[] {1}));
        assertThrows(ValidationException.class, () -> storage.store("tanpa-ekstensi", new byte[] {1}));
        assertThrows(ValidationException.class, () -> storage.store(null, new byte[] {1}));
        assertThrows(ValidationException.class, () -> storage.store("a.png", null));
        assertThrows(ValidationException.class, () -> storage.store("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> storage.store("a.png", new byte[LocalFileStorage.MAX_BYTES + 1]));
    }

    @Test
    void wrapsIoFailure(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("bukan-folder"), "x");
        LocalFileStorage storage = new LocalFileStorage(file);
        assertThrows(DomainException.class, () -> storage.store("a.png", new byte[] {1}));
    }

    @Test
    void extensionOfHandlesEdgeCases() {
        assertEquals("", LocalFileStorage.extensionOf(null));
        assertEquals("", LocalFileStorage.extensionOf("abc"));
        assertEquals("jpg", LocalFileStorage.extensionOf("a.b.JPG"));
    }
}
