package vn.nenanh.service;

import vn.nenanh.model.CompressionLevel;
import vn.nenanh.model.JpegImage;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

/** Thu nhỏ, xoay và nén ảnh. */
public final class ImageCompressor {

    private ImageCompressor() {}

    /** Đọc ảnh, xoay đúng chiều, thu nhỏ và mã hóa lại thành JPEG RGB. */
    public static JpegImage encode(byte[] input, CompressionLevel level) throws IOException {
        BufferedImage src = ImageIO.read(new ByteArrayInputStream(input));
        if (src == null) throw new IOException("Không đọc được ảnh");

        int orientation = ExifReader.orientation(input);
        double scale = Math.min(1.0, (double) level.maxPixel() / Math.max(src.getWidth(), src.getHeight()));
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
        BufferedImage small = resize(src, w, h);
        BufferedImage upright = rotate(small, orientation);

        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ImageOutputStream stream = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(stream);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(level.quality());
            writer.write(null, new IIOImage(upright, null, null), param);
        } finally {
            writer.dispose();
        }
        return new JpegImage(out.toByteArray(), upright.getWidth(), upright.getHeight());
    }

    /** Thu nhỏ từng bước một nửa để ảnh không bị răng cưa. Nền trong suốt thành trắng. */
    private static BufferedImage resize(BufferedImage src, int targetW, int targetH) {
        BufferedImage current = src;
        while (true) {
            int w = Math.max(targetW, current.getWidth() / 2);
            int h = Math.max(targetH, current.getHeight() / 2);
            BufferedImage next = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = next.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.drawImage(current, 0, 0, w, h, null);
            g.dispose();
            current = next;
            if (w == targetW && h == targetH) return current;
        }
    }

    private static BufferedImage rotate(BufferedImage img, int orientation) {
        if (orientation < 2 || orientation > 8) return img;
        int w = img.getWidth(), h = img.getHeight();
        AffineTransform t = switch (orientation) {
            case 2 -> new AffineTransform(-1, 0, 0, 1, w, 0);
            case 3 -> new AffineTransform(-1, 0, 0, -1, w, h);
            case 4 -> new AffineTransform(1, 0, 0, -1, 0, h);
            case 5 -> new AffineTransform(0, 1, 1, 0, 0, 0);
            case 6 -> new AffineTransform(0, 1, -1, 0, h, 0);
            case 7 -> new AffineTransform(0, -1, -1, 0, h, w);
            default -> new AffineTransform(0, -1, 1, 0, 0, w);
        };
        boolean swap = orientation >= 5;
        BufferedImage out = new BufferedImage(swap ? h : w, swap ? w : h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, t, null);
        g.dispose();
        return out;
    }

    public static String compressFile(Path file, Path folder, CompressionLevel level) throws IOException {
        byte[] input = Files.readAllBytes(file);
        byte[] result = encode(input, level).data();
        boolean isJpeg = input.length > 1 && (input[0] & 0xFF) == 0xFF && (input[1] & 0xFF) == 0xD8;
        // Ảnh gốc đã nhỏ hơn thì giữ nguyên
        if (isJpeg && input.length <= result.length) result = input;

        String name = file.getFileName().toString().replaceFirst("\\.[^.]+$", "");
        Path target = FileUtils.freePath(folder, name + "_nen", ".jpg");
        Files.write(target, result);
        return target.getFileName() + ": " + FileUtils.size(input.length) + " → " + FileUtils.size(result.length);
    }
}
