package vn.nenanh.service;

import java.nio.file.Files;
import java.nio.file.Path;

/** Các hàm tiện ích về file. */
public final class FileUtils {

    private FileUtils() {}

    /** Tạo tên file chưa tồn tại để không ghi đè. */
    public static Path freePath(Path folder, String name, String ext) {
        Path path = folder.resolve(name + ext);
        for (int i = 2; Files.exists(path); i++) path = folder.resolve(name + "_" + i + ext);
        return path;
    }

    public static String size(long bytes) {
        return bytes < 1024 * 1024
                ? String.format("%.0f KB", bytes / 1024.0)
                : String.format("%.2f MB", bytes / (1024.0 * 1024));
    }
}
