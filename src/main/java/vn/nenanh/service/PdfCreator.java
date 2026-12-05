package vn.nenanh.service;

import vn.nenanh.model.CompressionLevel;
import vn.nenanh.model.JpegImage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Gộp nhiều ảnh thành một file PDF, mỗi ảnh một trang. */
public final class PdfCreator {

    private PdfCreator() {}

    public static void create(List<Path> files, Path target, CompressionLevel level, boolean a4) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(pdf, "%PDF-1.4\n");

        int n = files.size();
        // Đối tượng 1: catalog, 2: danh sách trang, mỗi ảnh dùng 3 đối tượng
        offsets.add(pdf.size());
        write(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(3 + i * 3).append(" 0 R ");
        offsets.add(pdf.size());
        write(pdf, "2 0 obj\n<< /Type /Pages /Count " + n + " /Kids [ " + kids + "] >>\nendobj\n");

        for (int i = 0; i < n; i++) {
            JpegImage img = ImageCompressor.encode(Files.readAllBytes(files.get(i)), level);
            int page = 3 + i * 3, content = page + 1, image = page + 2;

            double pageW, pageH, w, h;
            if (a4) {
                boolean landscape = img.width() > img.height();
                pageW = landscape ? 842 : 595;
                pageH = landscape ? 595 : 842;
                double scale = Math.min((pageW - 40) / img.width(), (pageH - 40) / img.height());
                w = img.width() * scale;
                h = img.height() * scale;
            } else {
                pageW = w = img.width();
                pageH = h = img.height();
            }

            offsets.add(pdf.size());
            write(pdf, String.format(Locale.US,
                    "%d 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f] "
                    + "/Resources << /XObject << /Im %d 0 R >> >> /Contents %d 0 R >>\nendobj\n",
                    page, pageW, pageH, image, content));

            String draw = String.format(Locale.US, "q %.2f 0 0 %.2f %.2f %.2f cm /Im Do Q",
                    w, h, (pageW - w) / 2, (pageH - h) / 2);
            offsets.add(pdf.size());
            write(pdf, content + " 0 obj\n<< /Length " + draw.length() + " >>\nstream\n" + draw + "\nendstream\nendobj\n");

            offsets.add(pdf.size());
            write(pdf, image + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + img.width()
                    + " /Height " + img.height() + " /ColorSpace /DeviceRGB /BitsPerComponent 8"
                    + " /Filter /DCTDecode /Length " + img.data().length + " >>\nstream\n");
            pdf.write(img.data());
            write(pdf, "\nendstream\nendobj\n");
        }

        int xref = pdf.size();
        write(pdf, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) write(pdf, String.format(Locale.US, "%010d 00000 n \n", offset));
        write(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        Files.write(target, pdf.toByteArray());
    }

    private static void write(OutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }
}
