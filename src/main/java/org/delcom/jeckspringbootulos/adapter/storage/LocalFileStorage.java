package org.delcom.jeckspringbootulos.adapter.storage;

import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class LocalFileStorage implements IFileStorage {

    static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path directory;

    public LocalFileStorage(Path directory) {
        this.directory = directory;
    }

    @Override
    public String store(String originalName, byte[] content) {
        String ext = extensionOf(originalName);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format gambar harus png, jpg, jpeg, gif, atau webp");
        }
        if (content == null || content.length == 0) {
            throw new ValidationException("File gambar kosong");
        }
        if (content.length > MAX_BYTES) {
            throw new ValidationException("Ukuran gambar maksimal 5 MB");
        }
        String name = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(name), content);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file", e);
        }
        return "/uploads/" + name;
    }

    static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
