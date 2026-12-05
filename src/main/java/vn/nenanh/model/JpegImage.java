package vn.nenanh.model;

/** Ảnh JPEG sau khi xử lý. */
public record JpegImage(byte[] data, int width, int height) {}
