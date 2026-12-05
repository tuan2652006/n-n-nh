package vn.nenanh.service;

import java.nio.charset.StandardCharsets;

/** Đọc thông tin xoay ảnh trong file JPEG. */
public final class ExifReader {

    private ExifReader() {}

    /** Đọc thẻ xoay ảnh (EXIF Orientation) trong file JPEG. Mặc định là 1. */
    public static int orientation(byte[] d) {
        try {
            if ((d[0] & 0xFF) != 0xFF || (d[1] & 0xFF) != 0xD8) return 1;
            int p = 2;
            while (p + 4 < d.length && (d[p] & 0xFF) == 0xFF) {
                int marker = d[p + 1] & 0xFF;
                if (marker == 0xDA) break;
                int length = u16(d, p + 2, false);
                if (marker == 0xE1 && new String(d, p + 4, 4, StandardCharsets.US_ASCII).equals("Exif")) {
                    int tiff = p + 10;
                    boolean little = d[tiff] == 'I';
                    int ifd = tiff + u16(d, tiff + (little ? 4 : 6), little);
                    int count = u16(d, ifd, little);
                    for (int i = 0; i < count; i++) {
                        int entry = ifd + 2 + i * 12;
                        if (u16(d, entry, little) == 0x0112) return u16(d, entry + 8, little);
                    }
                }
                p += 2 + length;
            }
        } catch (IndexOutOfBoundsException ignored) {
            // Dữ liệu EXIF hỏng thì bỏ qua
        }
        return 1;
    }

    private static int u16(byte[] d, int p, boolean little) {
        int a = d[p] & 0xFF, b = d[p + 1] & 0xFF;
        return little ? (b << 8 | a) : (a << 8 | b);
    }
}
