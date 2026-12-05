module nenanh {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;          // ImageIO, xử lý ảnh

    exports vn.nenanh;
    opens vn.nenanh.ui to javafx.fxml;
}
