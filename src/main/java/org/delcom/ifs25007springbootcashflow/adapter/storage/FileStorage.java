package org.delcom.ifs25007springbootcashflow.adapter.storage;

import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Penyimpanan file lokal (UPLOAD_DIR); dilayani publik di /uploads/**. */
public class FileStorage {

    public static final String URL_PREFIX = "/uploads/";
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path root() {
        return root;
    }

    /** @return nama file relatif (UUID + ekstensi). */
    public String store(String originalName, InputStream content) throws DomainException {
        String extension = extension(originalName);
        if (!ALLOWED.contains(extension)) {
            throw new ValidationException("Format gambar harus PNG, JPG, GIF, atau WEBP");
        }
        String name = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(root);
            Files.copy(content, root.resolve(name));
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage(), e);
        }
        return name;
    }

    public String urlFor(String storedName) {
        return URL_PREFIX + storedName;
    }

    static String extension(String filename) {
        String name = Objects.requireNonNullElse(filename, "");
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
