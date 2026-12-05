package vn.nenanh.model;

/** Ba mức nén ảnh. Muốn đổi thông số chỉ cần sửa file này. */
public enum CompressionLevel {
    VUA("Vừa", 3000, 0.70f),
    MANH("Mạnh", 2048, 0.50f),
    SAU("Sâu", 1280, 0.30f);

    private final String label;
    private final int maxPixel;
    private final float quality;

    CompressionLevel(String label, int maxPixel, float quality) {
        this.label = label;
        this.maxPixel = maxPixel;
        this.quality = quality;
    }

    public int maxPixel() { return maxPixel; }

    public float quality() { return quality; }

    @Override
    public String toString() {
        return label + " (tối đa " + maxPixel + "px, chất lượng " + Math.round(quality * 100) + "%)";
    }
}
