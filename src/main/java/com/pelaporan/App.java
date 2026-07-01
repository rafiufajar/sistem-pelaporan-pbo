package com.pelaporan;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import com.pelaporan.report.ReportManager;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class App extends Application {
    private Stage stage;
    private DatabaseService db;
    private User currentUser;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.db = new DatabaseService();
        stage.setTitle("Sistem Pelaporan Fasilitas");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background: linear-gradient(to bottom right, #0f172a, #1d4ed8, #2563eb);");

        VBox card = new VBox(24);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(34));
        card.setMaxWidth(440);
        card.setMinHeight(500);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 24, 0.2, 0, 10);");

        Label title = new Label("Sistem Pelaporan Fasilitas");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#0f172a"));

        Label subtitle = new Label("Kelola laporan kerusakan, fasilitas, dan perbaikan dengan lebih cepat.");
        subtitle.setWrapText(true);
        subtitle.setTextFill(Color.web("#64748b"));
        subtitle.setAlignment(Pos.CENTER);

        VBox formPane = new VBox(14);
        formPane.setAlignment(Pos.CENTER);
        formPane.setPadding(new Insets(6));

        Label formTitle = new Label("Login");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        formTitle.setTextFill(Color.web("#0f172a"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefHeight(42);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Kata sandi");
        passwordField.setPrefHeight(42);

        TextField regNameField = new TextField();
        regNameField.setPromptText("Nama lengkap");
        regNameField.setPrefHeight(42);
        regNameField.setVisible(false);
        regNameField.setManaged(false);

        TextField regUsernameField = new TextField();
        regUsernameField.setPromptText("Username");
        regUsernameField.setPrefHeight(42);
        regUsernameField.setVisible(false);
        regUsernameField.setManaged(false);

        PasswordField regPasswordField = new PasswordField();
        regPasswordField.setPromptText("Kata sandi");
        regPasswordField.setPrefHeight(42);
        regPasswordField.setVisible(false);
        regPasswordField.setManaged(false);

        Button actionButton = new Button("Masuk");
        actionButton.setPrefHeight(42);
        actionButton.setMaxWidth(Double.MAX_VALUE);
        actionButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");

        Button switchButton = new Button("Belum punya akun? Daftar");
        switchButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-padding: 0;");

        Label statusLabel = new Label();
        statusLabel.setTextFill(Color.web("#dc2626"));
        statusLabel.setWrapText(true);
        statusLabel.setAlignment(Pos.CENTER);

        actionButton.setOnAction(e -> {
            if (formTitle.getText().equals("Login")) {
                Optional<User> user = db.authenticate(usernameField.getText(), passwordField.getText());
                if (user.isPresent()) {
                    currentUser = user.get();
                    showMainApplication();
                } else {
                    statusLabel.setTextFill(Color.web("#dc2626"));
                    statusLabel.setText("Login gagal. Periksa username dan password.");
                }
            } else {
                if (regNameField.getText().isBlank() || regUsernameField.getText().isBlank() || regPasswordField.getText().isBlank()) {
                    statusLabel.setTextFill(Color.web("#dc2626"));
                    statusLabel.setText("Semua field pendaftaran wajib diisi.");
                    return;
                }
                boolean success = db.registerUser(regNameField.getText().trim(), regUsernameField.getText().trim(), regPasswordField.getText());
                if (success) {
                    statusLabel.setTextFill(Color.web("#15803d"));
                    statusLabel.setText("Registrasi berhasil. Silakan login.");
                    toggleToLogin(formTitle, usernameField, passwordField, regNameField, regUsernameField, regPasswordField, actionButton, switchButton);
                } else {
                    statusLabel.setTextFill(Color.web("#dc2626"));
                    statusLabel.setText("Registrasi gagal. Username mungkin sudah dipakai.");
                }
            }
        });

        switchButton.setOnAction(e -> {
            if (formTitle.getText().equals("Login")) {
                toggleToRegister(formTitle, usernameField, passwordField, regNameField, regUsernameField, regPasswordField, actionButton, switchButton);
            } else {
                toggleToLogin(formTitle, usernameField, passwordField, regNameField, regUsernameField, regPasswordField, actionButton, switchButton);
            }
        });

        formPane.getChildren().addAll(formTitle, usernameField, passwordField, regNameField, regUsernameField, regPasswordField, actionButton, switchButton);
        card.getChildren().addAll(title, subtitle, formPane, statusLabel);
        root.getChildren().add(card);
        Scene scene = new Scene(root, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private void toggleToRegister(Label formTitle, TextField usernameField, PasswordField passwordField,
                                   TextField regNameField, TextField regUsernameField, PasswordField regPasswordField,
                                   Button actionButton, Button switchButton) {
        formTitle.setText("Daftar Akun");
        actionButton.setText("Buat Akun");
        switchButton.setText("Sudah punya akun? Masuk");
        usernameField.setVisible(false);
        usernameField.setManaged(false);
        passwordField.setVisible(false);
        passwordField.setManaged(false);
        regNameField.setVisible(true);
        regNameField.setManaged(true);
        regUsernameField.setVisible(true);
        regUsernameField.setManaged(true);
        regPasswordField.setVisible(true);
        regPasswordField.setManaged(true);
    }

    private void toggleToLogin(Label formTitle, TextField usernameField, PasswordField passwordField,
                               TextField regNameField, TextField regUsernameField, PasswordField regPasswordField,
                               Button actionButton, Button switchButton) {
        formTitle.setText("Login");
        actionButton.setText("Masuk");
        switchButton.setText("Belum punya akun? Daftar");
        usernameField.setVisible(true);
        usernameField.setManaged(true);
        passwordField.setVisible(true);
        passwordField.setManaged(true);
        regNameField.setVisible(false);
        regNameField.setManaged(false);
        regUsernameField.setVisible(false);
        regUsernameField.setManaged(false);
        regPasswordField.setVisible(false);
        regPasswordField.setManaged(false);
    }

    private void showMainApplication() {
        BorderPane mainPane = new BorderPane();
        mainPane.getStyleClass().add("app-root");

        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);
        sidebar.setPadding(new Insets(24));

        Label appName = new Label("Pelaporan Fasilitas");
        appName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        appName.setTextFill(Color.WHITE);

        Label welcome = new Label("Halo, " + currentUser.nama);
        welcome.setTextFill(Color.web("#dbeafe"));

        Label roleLabel = new Label(currentUser.isAdmin ? "Akses: Admin" : "Akses: User");
        roleLabel.setTextFill(Color.web("#bfdbfe"));

        Button dashboardBtn = new Button("Dashboard");
        Button fasilitasBtn = new Button("Fasilitas");
        Button laporanBtn = new Button("Laporan");
        Button perbaikanBtn = new Button("Perbaikan");
        Button pdfBtn = new Button("Laporan PDF");
        Button logoutBtn = new Button("Keluar");

        for (Button b : new Button[]{dashboardBtn, fasilitasBtn, laporanBtn, perbaikanBtn, pdfBtn, logoutBtn}) {
            b.setMaxWidth(Double.MAX_VALUE);
            b.setAlignment(Pos.CENTER_LEFT);
            b.getStyleClass().add("nav-button");
        }

        dashboardBtn.setOnAction(e -> loadDashboard(mainPane));
        fasilitasBtn.setOnAction(e -> loadFacilities(mainPane));
        laporanBtn.setOnAction(e -> loadReports(mainPane));
        perbaikanBtn.setOnAction(e -> loadRepairs(mainPane));
        pdfBtn.setOnAction(e -> loadPdfPanel(mainPane));
        logoutBtn.setOnAction(e -> showLogin());

        sidebar.getChildren().addAll(appName, welcome, roleLabel, new Separator(), dashboardBtn, fasilitasBtn, laporanBtn, perbaikanBtn, pdfBtn, logoutBtn);

        mainPane.setLeft(sidebar);
        loadDashboard(mainPane);

        Scene scene = new Scene(mainPane, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private void loadDashboard(BorderPane mainPane) {
        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");

        Map<String, Integer> stats = db.getDashboardStats();
        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(16);

        addStatCard(cards, 0, 0, "Total Fasilitas", stats.getOrDefault("fasilitas", 0).toString(), "#2563eb");
        addStatCard(cards, 1, 0, "Laporan Menunggu", stats.getOrDefault("menunggu", 0).toString(), "#f59e0b");
        addStatCard(cards, 0, 1, "Laporan Diproses", stats.getOrDefault("diproses", 0).toString(), "#10b981");
        addStatCard(cards, 1, 1, "Laporan Selesai", stats.getOrDefault("selesai", 0).toString(), "#7c3aed");

        content.getChildren().addAll(title, cards);
        mainPane.setCenter(content);
    }

    private void addStatCard(GridPane cards, int col, int row, String label, String value, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0.2, 0, 4);");

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        valueLabel.setTextFill(Color.web(color));

        Label descLabel = new Label(label);
        descLabel.setTextFill(Color.web("#64748b"));

        card.getChildren().addAll(valueLabel, descLabel);
        cards.add(card, col, row);
    }

    private void loadFacilities(BorderPane mainPane) {
        VBox content = new VBox(14);
        content.setPadding(new Insets(24));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Daftar Fasilitas");
        title.getStyleClass().add("page-title");
        Button addButton = new Button("Tambah Fasilitas");
        addButton.setDisable(!currentUser.isAdmin);
        addButton.setOnAction(e -> {
            if (!currentUser.isAdmin) {
                showError("Akses ditolak", "Hanya admin yang bisa mengelola fasilitas.");
                return;
            }
            showFacilityDialog(null);
        });
        toolbar.getChildren().addAll(title, addButton);

        TableView<Facility> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(db.listFacilities()));

        TableColumn<Facility, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty().asObject());

        TableColumn<Facility, String> namaCol = new TableColumn<>("Nama");
        namaCol.setCellValueFactory(c -> c.getValue().namaProperty());

        TableColumn<Facility, String> lokasiCol = new TableColumn<>("Lokasi");
        lokasiCol.setCellValueFactory(c -> c.getValue().lokasiProperty());

        TableColumn<Facility, String> kategoriCol = new TableColumn<>("Kategori");
        kategoriCol.setCellValueFactory(c -> c.getValue().kategoriProperty());

        TableColumn<Facility, String> kondisiCol = new TableColumn<>("Kondisi");
        kondisiCol.setCellValueFactory(c -> c.getValue().kondisiProperty());

        table.getColumns().setAll(idCol, namaCol, lokasiCol, kategoriCol, kondisiCol);

        HBox actionRow = new HBox(10);
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Hapus");
        editBtn.setDisable(!currentUser.isAdmin);
        deleteBtn.setDisable(!currentUser.isAdmin);
        editBtn.setOnAction(e -> {
            if (!currentUser.isAdmin) {
                showError("Akses ditolak", "Hanya admin yang bisa mengedit fasilitas.");
                return;
            }
            Facility selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showFacilityDialog(selected);
        });
        deleteBtn.setOnAction(e -> {
            if (!currentUser.isAdmin) {
                showError("Akses ditolak", "Hanya admin yang bisa menghapus fasilitas.");
                return;
            }
            Facility selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                db.deleteFacility(selected.id);
                table.setItems(FXCollections.observableArrayList(db.listFacilities()));
            }
        });
        actionRow.getChildren().addAll(editBtn, deleteBtn);

        content.getChildren().addAll(toolbar, table, actionRow);
        mainPane.setCenter(content);
    }

    private void showFacilityDialog(Facility facility) {
        Dialog<Facility> dialog = new Dialog<>();
        dialog.setTitle(facility == null ? "Tambah Fasilitas" : "Edit Fasilitas");

        TextField namaField = new TextField();
        TextField lokasiField = new TextField();
        TextField kategoriField = new TextField();
        TextField kondisiField = new TextField();

        if (facility != null) {
            namaField.setText(facility.nama);
            lokasiField.setText(facility.lokasi);
            kategoriField.setText(facility.kategori);
            kondisiField.setText(facility.kondisi);
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("Nama Fasilitas"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Lokasi"), 0, 1);
        grid.add(lokasiField, 1, 1);
        grid.add(new Label("Kategori"), 0, 2);
        grid.add(kategoriField, 1, 2);
        grid.add(new Label("Kondisi"), 0, 3);
        grid.add(kondisiField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Facility item = new Facility(
                        facility == null ? 0 : facility.id,
                        namaField.getText(),
                        lokasiField.getText(),
                        kategoriField.getText(),
                        kondisiField.getText());
                db.saveFacility(item);
                return item;
            }
            return null;
        });
        dialog.showAndWait();
    }

    private void loadReports(BorderPane mainPane) {
        VBox content = new VBox(14);
        content.setPadding(new Insets(24));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Daftar Laporan Kerusakan");
        title.getStyleClass().add("page-title");
        Button addButton = new Button("Buat Laporan");
        addButton.setOnAction(e -> showReportDialog());
        toolbar.getChildren().addAll(title, addButton);

        TableView<Report> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(db.listReports()));

        TableColumn<Report, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        TableColumn<Report, String> userCol = new TableColumn<>("Pelapor");
        userCol.setCellValueFactory(c -> c.getValue().userNameProperty());
        TableColumn<Report, String> fasilitasCol = new TableColumn<>("Fasilitas");
        fasilitasCol.setCellValueFactory(c -> c.getValue().facilityNameProperty());
        TableColumn<Report, String> tanggalCol = new TableColumn<>("Tanggal");
        tanggalCol.setCellValueFactory(c -> c.getValue().tanggalProperty());
        TableColumn<Report, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> c.getValue().statusProperty());
        TableColumn<Report, String> descCol = new TableColumn<>("Deskripsi");
        descCol.setCellValueFactory(c -> c.getValue().deskripsiProperty());

        table.getColumns().setAll(idCol, userCol, fasilitasCol, tanggalCol, statusCol, descCol);

        HBox actionRow = new HBox(10);
        if (currentUser.isAdmin) {
            ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Diproses", "Selesai"));
            statusBox.setPromptText("Ubah status");
            Button updateBtn = new Button("Simpan Status");
            updateBtn.setOnAction(e -> {
                Report selected = table.getSelectionModel().getSelectedItem();
                if (selected != null && statusBox.getValue() != null) {
                    db.updateReportStatus(selected.id, statusBox.getValue());
                    table.setItems(FXCollections.observableArrayList(db.listReports()));
                }
            });
            actionRow.getChildren().addAll(statusBox, updateBtn);
        } else {
            Label note = new Label("Hanya admin yang bisa mengubah status laporan.");
            note.setTextFill(Color.web("#64748b"));
            actionRow.getChildren().add(note);
        }

        content.getChildren().addAll(toolbar, table, actionRow);
        mainPane.setCenter(content);
    }

    private void showReportDialog() {
        Dialog<Report> dialog = new Dialog<>();
        dialog.setTitle("Buat Laporan Kerusakan");

        ComboBox<Facility> facilityBox = new ComboBox<>(FXCollections.observableArrayList(db.listFacilities()));
        facilityBox.setPromptText("Pilih fasilitas");
        DatePicker tanggalPicker = new DatePicker(LocalDate.now());
        TextArea deskripsiArea = new TextArea();
        deskripsiArea.setPromptText("Tuliskan detail kerusakan");
        deskripsiArea.setPrefRowCount(4);
        ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Diproses", "Selesai"));
        statusBox.setValue("Menunggu");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("Fasilitas"), 0, 0);
        grid.add(facilityBox, 1, 0);
        grid.add(new Label("Tanggal"), 0, 1);
        grid.add(tanggalPicker, 1, 1);
        grid.add(new Label("Status"), 0, 2);
        grid.add(statusBox, 1, 2);
        grid.add(new Label("Deskripsi"), 0, 3);
        grid.add(deskripsiArea, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && facilityBox.getValue() != null) {
                Report report = new Report(0, currentUser.id, 0, facilityBox.getValue().id, tanggalPicker.getValue().toString(), deskripsiArea.getText(), statusBox.getValue());
                db.saveReport(report);
                return report;
            }
            return null;
        });
        dialog.showAndWait();
    }

    private void loadRepairs(BorderPane mainPane) {
        VBox content = new VBox(14);
        content.setPadding(new Insets(24));

        Label title = new Label("Riwayat Perbaikan");
        title.getStyleClass().add("page-title");

        TableView<Repair> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(db.listRepairs()));

        TableColumn<Repair, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        TableColumn<Repair, String> laporanCol = new TableColumn<>("Laporan");
        laporanCol.setCellValueFactory(c -> c.getValue().laporanProperty());
        TableColumn<Repair, String> tanggalCol = new TableColumn<>("Tanggal");
        tanggalCol.setCellValueFactory(c -> c.getValue().tanggalProperty());
        TableColumn<Repair, String> tindakanCol = new TableColumn<>("Tindakan");
        tindakanCol.setCellValueFactory(c -> c.getValue().tindakanProperty());
        TableColumn<Repair, String> biayaCol = new TableColumn<>("Biaya");
        biayaCol.setCellValueFactory(c -> c.getValue().biayaProperty());

        table.getColumns().setAll(idCol, laporanCol, tanggalCol, tindakanCol, biayaCol);

        Button addButton = new Button("Tambah Perbaikan");
        addButton.setDisable(!currentUser.isAdmin);
        addButton.setOnAction(e -> {
            if (!currentUser.isAdmin) {
                showError("Akses ditolak", "Hanya admin yang bisa menambahkan perbaikan.");
                return;
            }
            showRepairDialog();
        });

        content.getChildren().addAll(title, addButton, table);
        mainPane.setCenter(content);
    }

    private void showRepairDialog() {
        Dialog<Repair> dialog = new Dialog<>();
        dialog.setTitle("Tambah Perbaikan");

        ComboBox<Report> reportBox = new ComboBox<>(FXCollections.observableArrayList(db.listReports()));
        reportBox.setPromptText("Pilih laporan");
        DatePicker tanggalPicker = new DatePicker(LocalDate.now());
        TextArea tindakanArea = new TextArea();
        tindakanArea.setPromptText("Tindakan yang dilakukan");
        TextArea keteranganArea = new TextArea();
        keteranganArea.setPromptText("Keterangan tambahan");
        TextField biayaField = new TextField("0");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("Laporan"), 0, 0);
        grid.add(reportBox, 1, 0);
        grid.add(new Label("Tanggal"), 0, 1);
        grid.add(tanggalPicker, 1, 1);
        grid.add(new Label("Tindakan"), 0, 2);
        grid.add(tindakanArea, 1, 2);
        grid.add(new Label("Keterangan"), 0, 3);
        grid.add(keteranganArea, 1, 3);
        grid.add(new Label("Biaya"), 0, 4);
        grid.add(biayaField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && reportBox.getValue() != null) {
                Repair repair = new Repair(0, reportBox.getValue().id, tanggalPicker.getValue().toString(), tindakanArea.getText(), keteranganArea.getText(), biayaField.getText());
                db.saveRepair(repair);
                return repair;
            }
            return null;
        });
        dialog.showAndWait();
    }

    private void loadPdfPanel(BorderPane mainPane) {
        VBox content = new VBox(18);
        content.setPadding(new Insets(24));
        Label title = new Label("Laporan PDF");
        title.getStyleClass().add("page-title");

        Label desc = new Label("Buat laporan PDF dari data MySQL melalui JasperReports.");
        desc.setWrapText(true);

        Button exportBtn = new Button("Ekspor Laporan PDF");
        Button openBtn = new Button("Baca PDF");
        Button printBtn = new Button("Cetak Laporan Jasper");
        exportBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Simpan Laporan PDF");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = chooser.showSaveDialog(stage);
            if (file != null) {
                try {
                    ReportManager reportManager = new ReportManager(db);
                    reportManager.exportToPdf("laporan_kerusakan.jrxml", file.getAbsolutePath());
                    showInfo("Berhasil", "Laporan PDF JasperReports berhasil disimpan di " + file.getAbsolutePath());
                } catch (Exception ex) {
                    showError("Gagal mengekspor PDF dari database", ex.getMessage());
                }
            }
        });
        openBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Buka File PDF");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = chooser.showOpenDialog(stage);
            if (file != null) {
                try {
                    String contentText = db.readPdfText(file.toPath());
                    TextArea area = new TextArea(contentText);
                    area.setEditable(false);
                    area.setWrapText(true);
                    Dialog<String> dialog = new Dialog<>();
                    dialog.setTitle("Isi PDF");
                    dialog.getDialogPane().setContent(area);
                    dialog.getDialogPane().getButtonTypes().setAll(ButtonType.CLOSE);
                    dialog.showAndWait();
                } catch (Exception ex) {
                    showError("Gagal membaca PDF", ex.getMessage());
                }
            }
        });

        printBtn.setOnAction(e -> {
            try {
                ReportManager reportManager = new ReportManager(db);
                reportManager.showPreview("laporan_kerusakan.jrxml");
            } catch (Exception ex) {
                showError("Gagal membuka preview laporan", ex.getMessage());
            }
        });

        content.getChildren().addAll(title, desc, exportBtn, openBtn, printBtn);
        mainPane.setCenter(content);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class DatabaseService {
        private final String connectionUrl;
        private final String username;
        private final String password;

        public DatabaseService() {
            this.connectionUrl = System.getProperty("db.url", "jdbc:mysql://localhost:3306/sistem_pelaporan?useSSL=false&serverTimezone=UTC");
            this.username = System.getProperty("db.user", "root");
            this.password = System.getProperty("db.password", "");
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("MySQL JDBC Driver tidak ditemukan", e);
            }
        }

        public String getConnectionUrl() {
            return connectionUrl;
        }

        private Connection connect() throws SQLException {
            return DriverManager.getConnection(connectionUrl, username, password);
        }

        public Connection getConnection() throws SQLException {
            return connect();
        }

        public boolean registerUser(String nama, String username, String password) {
            String sql = "INSERT INTO users (nama, username, password) VALUES (?, ?, ?)";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nama);
                ps.setString(2, username);
                ps.setString(3, password);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                return false;
            }
        }

        public Optional<User> authenticate(String username, String password) {
            String sql = "SELECT id_user, nama, username FROM users WHERE username = ? AND password = ?";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int userId = rs.getInt("id_user");
                        boolean isAdmin = isAdmin(userId);
                        return Optional.of(new User(userId, rs.getString("nama"), rs.getString("username"), isAdmin));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menghubungkan ke database", e);
            }
            return Optional.empty();
        }

        private boolean isAdmin(int userId) {
            String sql = "SELECT 1 FROM admins WHERE id_user = ?";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            } catch (SQLException e) {
                return false;
            }
        }

        public List<Facility> listFacilities() {
            List<Facility> facilities = new ArrayList<>();
            String sql = "SELECT id_fasilitas, nama_fasilitas, lokasi, kategori, kondisi FROM fasilitas ORDER BY id_fasilitas";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facilities.add(new Facility(rs.getInt("id_fasilitas"), rs.getString("nama_fasilitas"), rs.getString("lokasi"), rs.getString("kategori"), rs.getString("kondisi")));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil fasilitas", e);
            }
            return facilities;
        }

        public void saveFacility(Facility facility) {
            if (facility.id > 0) {
                String sql = "UPDATE fasilitas SET nama_fasilitas = ?, lokasi = ?, kategori = ?, kondisi = ? WHERE id_fasilitas = ?";
                try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, facility.nama);
                    ps.setString(2, facility.lokasi);
                    ps.setString(3, facility.kategori);
                    ps.setString(4, facility.kondisi);
                    ps.setInt(5, facility.id);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("Gagal memperbarui fasilitas", e);
                }
            } else {
                String sql = "INSERT INTO fasilitas (nama_fasilitas, lokasi, kategori, kondisi) VALUES (?, ?, ?, ?)";
                try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, facility.nama);
                    ps.setString(2, facility.lokasi);
                    ps.setString(3, facility.kategori);
                    ps.setString(4, facility.kondisi);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("Gagal menambahkan fasilitas", e);
                }
            }
        }

        public void deleteFacility(int facilityId) {
            String sql = "DELETE FROM fasilitas WHERE id_fasilitas = ?";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, facilityId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menghapus fasilitas", e);
            }
        }

        public List<Report> listReports() {
            List<Report> reports = new ArrayList<>();
            String sql = "SELECT lk.id_laporan, lk.id_user, lk.id_fasilitas, lk.tanggal, lk.deskripsi, lk.status, u.nama AS nama_user, f.nama_fasilitas FROM laporan_kerusakan lk JOIN users u ON lk.id_user = u.id_user JOIN fasilitas f ON lk.id_fasilitas = f.id_fasilitas ORDER BY lk.tanggal DESC";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reports.add(new Report(rs.getInt("id_laporan"), rs.getInt("id_user"), 0, rs.getInt("id_fasilitas"), rs.getString("tanggal"), rs.getString("deskripsi"), rs.getString("status"), rs.getString("nama_user"), rs.getString("nama_fasilitas")));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil laporan", e);
            }
            return reports;
        }

        public void saveReport(Report report) {
            String sql = "INSERT INTO laporan_kerusakan (id_user, id_fasilitas, tanggal, deskripsi, status) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, report.userId);
                ps.setInt(2, report.facilityId);
                ps.setDate(3, Date.valueOf(report.tanggal));
                ps.setString(4, report.deskripsi);
                ps.setString(5, report.status);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menambahkan laporan", e);
            }
        }

        public void updateReportStatus(int reportId, String status) {
            String sql = "UPDATE laporan_kerusakan SET status = ? WHERE id_laporan = ?";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, reportId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengubah status", e);
            }
        }

        public List<Repair> listRepairs() {
            List<Repair> repairs = new ArrayList<>();
            String sql = "SELECT p.id_perbaikan, p.id_laporan, p.tanggal_perbaikan, p.tindakan, p.keterangan, p.biaya, lk.id_laporan AS report_id FROM perbaikan p JOIN laporan_kerusakan lk ON p.id_laporan = lk.id_laporan ORDER BY p.tanggal_perbaikan DESC";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    repairs.add(new Repair(rs.getInt("id_perbaikan"), rs.getInt("id_laporan"), rs.getString("tanggal_perbaikan"), rs.getString("tindakan"), rs.getString("keterangan"), rs.getBigDecimal("biaya").toPlainString(), "Laporan #" + rs.getInt("id_laporan")));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil perbaikan", e);
            }
            return repairs;
        }

        public void saveRepair(Repair repair) {
            String sql = "INSERT INTO perbaikan (id_laporan, tanggal_perbaikan, tindakan, keterangan, biaya) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, repair.reportId);
                ps.setDate(2, Date.valueOf(repair.tanggal));
                ps.setString(3, repair.tindakan);
                ps.setString(4, repair.keterangan);
                ps.setBigDecimal(5, new java.math.BigDecimal(repair.biaya));
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menambahkan perbaikan", e);
            }
        }

        public Map<String, Integer> getDashboardStats() {
            Map<String, Integer> stats = new HashMap<>();
            try (Connection con = connect()) {
                try (Statement st = con.createStatement()) {
                    ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total_fasilitas FROM fasilitas");
                    if (rs.next()) stats.put("fasilitas", rs.getInt("total_fasilitas"));
                }
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM laporan_kerusakan WHERE status = ?")) {
                    ps.setString(1, "Menunggu");
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) stats.put("menunggu", rs.getInt("total"));
                }
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM laporan_kerusakan WHERE status = ?")) {
                    ps.setString(1, "Diproses");
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) stats.put("diproses", rs.getInt("total"));
                }
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM laporan_kerusakan WHERE status = ?")) {
                    ps.setString(1, "Selesai");
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) stats.put("selesai", rs.getInt("total"));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil statistik", e);
            }
            return stats;
        }

        public void exportReportsToPdf(Path path) throws IOException {
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                    stream.newLineAtOffset(50, 750);
                    stream.showText("Laporan Sistem Pelaporan Fasilitas");
                    stream.endText();

                    List<Report> reports = listReports();
                    int y = 720;
                    stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                    for (Report report : reports) {
                        if (y < 70) break;
                        String line = report.tanggal + " | " + report.facilityName + " | " + report.status + " | " + report.deskripsi;
                        stream.beginText();
                        stream.newLineAtOffset(50, y);
                        stream.showText(line.length() > 120 ? line.substring(0, 120) : line);
                        stream.endText();
                        y -= 16;
                    }
                }
                document.save(path.toFile());
            }
        }

        public String readPdfText(Path path) throws IOException {
            try (PDDocument document = Loader.loadPDF(path.toFile())) {
                org.apache.pdfbox.text.PDFTextStripper stripper = new org.apache.pdfbox.text.PDFTextStripper();
                return stripper.getText(document);
            }
        }
    }

    public static class User {
        public final int id;
        public final String nama;
        public final String username;
        public final boolean isAdmin;

        public User(int id, String nama, String username, boolean isAdmin) {
            this.id = id;
            this.nama = nama;
            this.username = username;
            this.isAdmin = isAdmin;
        }
    }

    public static class Facility {
        public final int id;
        public final String nama;
        public final String lokasi;
        public final String kategori;
        public final String kondisi;

        public Facility(int id, String nama, String lokasi, String kategori, String kondisi) {
            this.id = id;
            this.nama = nama;
            this.lokasi = lokasi;
            this.kategori = kategori;
            this.kondisi = kondisi;
        }

        public javafx.beans.property.IntegerProperty idProperty() {
            return new javafx.beans.property.SimpleIntegerProperty(id);
        }

        public javafx.beans.property.StringProperty namaProperty() {
            return new javafx.beans.property.SimpleStringProperty(nama);
        }

        public javafx.beans.property.StringProperty lokasiProperty() {
            return new javafx.beans.property.SimpleStringProperty(lokasi);
        }

        public javafx.beans.property.StringProperty kategoriProperty() {
            return new javafx.beans.property.SimpleStringProperty(kategori);
        }

        public javafx.beans.property.StringProperty kondisiProperty() {
            return new javafx.beans.property.SimpleStringProperty(kondisi);
        }
    }

    public static class Report {
        public final int id;
        public final int userId;
        public final int adminId;
        public final int facilityId;
        public final String tanggal;
        public final String deskripsi;
        public final String status;
        public final String userName;
        public final String facilityName;

        public Report(int id, int userId, int adminId, int facilityId, String tanggal, String deskripsi, String status) {
            this(id, userId, adminId, facilityId, tanggal, deskripsi, status, "", "");
        }

        public Report(int id, int userId, int adminId, int facilityId, String tanggal, String deskripsi, String status, String userName, String facilityName) {
            this.id = id;
            this.userId = userId;
            this.adminId = adminId;
            this.facilityId = facilityId;
            this.tanggal = tanggal;
            this.deskripsi = deskripsi;
            this.status = status;
            this.userName = userName;
            this.facilityName = facilityName;
        }

        public javafx.beans.property.IntegerProperty idProperty() {
            return new javafx.beans.property.SimpleIntegerProperty(id);
        }

        public javafx.beans.property.StringProperty userNameProperty() {
            return new javafx.beans.property.SimpleStringProperty(userName);
        }

        public javafx.beans.property.StringProperty facilityNameProperty() {
            return new javafx.beans.property.SimpleStringProperty(facilityName);
        }

        public javafx.beans.property.StringProperty tanggalProperty() {
            return new javafx.beans.property.SimpleStringProperty(tanggal);
        }

        public javafx.beans.property.StringProperty statusProperty() {
            return new javafx.beans.property.SimpleStringProperty(status);
        }

        public javafx.beans.property.StringProperty deskripsiProperty() {
            return new javafx.beans.property.SimpleStringProperty(deskripsi);
        }
    }

    public static class Repair {
        public final int id;
        public final int reportId;
        public final String tanggal;
        public final String tindakan;
        public final String keterangan;
        public final String biaya;
        public final String laporanLabel;

        public Repair(int id, int reportId, String tanggal, String tindakan, String keterangan, String biaya) {
            this(id, reportId, tanggal, tindakan, keterangan, biaya, "Laporan #" + reportId);
        }

        public Repair(int id, int reportId, String tanggal, String tindakan, String keterangan, String biaya, String laporanLabel) {
            this.id = id;
            this.reportId = reportId;
            this.tanggal = tanggal;
            this.tindakan = tindakan;
            this.keterangan = keterangan;
            this.biaya = biaya;
            this.laporanLabel = laporanLabel;
        }

        public javafx.beans.property.IntegerProperty idProperty() {
            return new javafx.beans.property.SimpleIntegerProperty(id);
        }

        public javafx.beans.property.StringProperty laporanProperty() {
            return new javafx.beans.property.SimpleStringProperty(laporanLabel);
        }

        public javafx.beans.property.StringProperty tanggalProperty() {
            return new javafx.beans.property.SimpleStringProperty(tanggal);
        }

        public javafx.beans.property.StringProperty tindakanProperty() {
            return new javafx.beans.property.SimpleStringProperty(tindakan);
        }

        public javafx.beans.property.StringProperty biayaProperty() {
            return new javafx.beans.property.SimpleStringProperty("Rp " + biaya);
        }
    }
}
