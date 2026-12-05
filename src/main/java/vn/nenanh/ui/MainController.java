package vn.nenanh.ui;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import vn.nenanh.model.CompressionLevel;
import vn.nenanh.service.FileUtils;
import vn.nenanh.service.ImageCompressor;
import vn.nenanh.service.PdfCreator;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** Xử lý sự kiện cho giao diện main.fxml. */
public class MainController {

    @FXML private Pane root;
    @FXML private ListView<Path> fileList;
    @FXML private ComboBox<CompressionLevel> levelBox;
    @FXML private CheckBox a4Check;
    @FXML private TextArea logArea;
    @FXML private ProgressIndicator progress;

    @FXML
    private void initialize() {
        levelBox.getItems().setAll(CompressionLevel.values());
        levelBox.getSelectionModel().selectFirst();
        fileList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    @FXML
    private void onAdd() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Ảnh JPEG, PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        List<File> files = chooser.showOpenMultipleDialog(window());
        if (files == null) return;
        for (File file : files) {
            if (!fileList.getItems().contains(file.toPath())) fileList.getItems().add(file.toPath());
        }
    }

    @FXML
    private void onRemove() {
        List<Path> selected = new ArrayList<>(fileList.getSelectionModel().getSelectedItems());
        fileList.getItems().removeAll(selected);
    }

    @FXML
    private void onClear() {
        fileList.getItems().clear();
    }

    @FXML
    private void onCompress() {
        if (isEmpty()) return;
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Chọn thư mục lưu ảnh đã nén");
        File folder = chooser.showDialog(window());
        if (folder == null) return;

        List<Path> files = List.copyOf(fileList.getItems());
        CompressionLevel level = levelBox.getValue();
        runInBackground(() -> {
            StringBuilder report = new StringBuilder();
            for (Path file : files) {
                try {
                    report.append(ImageCompressor.compressFile(file, folder.toPath(), level));
                } catch (Exception e) {
                    report.append(file.getFileName()).append(": lỗi - ").append(e.getMessage());
                }
                report.append('\n');
            }
            return report + "Đã lưu vào: " + folder;
        });
    }

    @FXML
    private void onCreatePdf() {
        if (isEmpty()) return;
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("tai_lieu.pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File target = chooser.showSaveDialog(window());
        if (target == null) return;

        List<Path> files = List.copyOf(fileList.getItems());
        CompressionLevel level = levelBox.getValue();
        boolean a4 = a4Check.isSelected();
        runInBackground(() -> {
            PdfCreator.create(files, target.toPath(), level, a4);
            return "Đã tạo PDF: " + target + " (" + FileUtils.size(Files.size(target.toPath())) + ")";
        });
    }

    private boolean isEmpty() {
        if (!fileList.getItems().isEmpty()) return false;
        new Alert(Alert.AlertType.INFORMATION, "Hãy thêm ảnh trước.").showAndWait();
        return true;
    }

    private Window window() {
        return root.getScene().getWindow();
    }

    /** Chạy ở luồng nền để giao diện không bị treo. */
    private void runInBackground(Callable<String> work) {
        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(e -> finish(task.getValue()));
        task.setOnFailed(e -> finish("Lỗi: " + task.getException().getMessage()));

        root.setDisable(true);
        progress.setVisible(true);
        logArea.setText("Đang xử lý...");
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void finish(String message) {
        logArea.setText(message);
        progress.setVisible(false);
        root.setDisable(false);
    }
}
