package com.wifi.tool;

import com.wifi.tool.model.WifiNetwork;
import com.wifi.tool.service.WifiService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.InputStreamReader;

public class MainApp extends Application {

    private final WifiService wifiService = new WifiService();
    private TextArea logArea;
    private TableView<WifiNetwork> networkTable;
    private Button scanButton;
    private Button attackButton;
    private Label statusLabel;
    private static TextArea terminalArea;
    private Stage terminalStage;

    public static void logTerminal(String msg) {
        if (terminalArea != null) {
            Platform.runLater(() -> terminalArea.appendText(msg + "\n"));
        }
    }

    @Override
    public void start(Stage stage) {
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem terminalItem = new MenuItem("Terminal");
        terminalItem.setOnAction(e -> openTerminal());
        fileMenu.getItems().add(terminalItem);
        menuBar.getMenus().add(fileMenu);

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

        scanButton = new Button("Scan Networks");
        scanButton.setStyle("-fx-base: #4CAF50; -fx-text-fill: white;");
        scanButton.setOnAction(e -> toggleScan());

        attackButton = new Button("Start Attack");
        attackButton.setDisable(true);
        attackButton.setStyle("-fx-base: #f44336; -fx-text-fill: white;");
        attackButton.setOnAction(e -> startAttack());

        Button runCmdButton = new Button("Run Command");
        runCmdButton.setOnAction(e -> openCommandWindow());

        statusLabel = new Label("Ready");
        statusLabel.setStyle("-fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(scanButton, spacer, statusLabel, attackButton, runCmdButton);

        // --- Center Section: Network Table ---
        networkTable = new TableView<>();
        networkTable.setItems(wifiService.getNetworks());
        networkTable.setPlaceholder(new Label("No networks found. Click 'Scan Networks' to start."));

        TableColumn<WifiNetwork, String> ssidCol = new TableColumn<>("SSID");
        ssidCol.setCellValueFactory(new PropertyValueFactory<>("essid"));
        ssidCol.setPrefWidth(150);

        TableColumn<WifiNetwork, String> bssidCol = new TableColumn<>("BSSID");
        bssidCol.setCellValueFactory(new PropertyValueFactory<>("bssid"));
        bssidCol.setPrefWidth(140);

        TableColumn<WifiNetwork, Number> chanCol = new TableColumn<>("Channel");
        chanCol.setCellValueFactory(new PropertyValueFactory<>("channel"));
        chanCol.setPrefWidth(60);

        TableColumn<WifiNetwork, String> encCol = new TableColumn<>("Encryption");
        encCol.setCellValueFactory(new PropertyValueFactory<>("encryption"));
        encCol.setPrefWidth(80);

        TableColumn<WifiNetwork, Number> pwrCol = new TableColumn<>("Power");
        pwrCol.setCellValueFactory(new PropertyValueFactory<>("power"));
        pwrCol.setPrefWidth(60);

        networkTable.getColumns().addAll(ssidCol, bssidCol, chanCol, encCol, pwrCol);
        networkTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            attackButton.setDisable(newVal == null);
        });
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(150);
        logArea.setPromptText("Process logs will appear here...");
        logArea.setStyle(
                "-fx-control-inner-background: black; -fx-text-fill: #00ff00; -fx-font-family: 'Consolas', 'Monospace';");

        VBox bottomBox = new VBox(5, new Label("Attack Logs:"), logArea);
        bottomBox.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(new VBox(menuBar, topBar));
        root.setCenter(networkTable);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 700, 500);
        stage.setTitle("Wifi Security Audit Tool");
        stage.setScene(scene);
        stage.show();
    }

    private void toggleScan() {
        if (scanButton.getText().equals("Scan Networks")) {
            log("Starting network scan...");
            wifiService.startScan();
            scanButton.setText("Stop Scan");
            statusLabel.setText("Scanning...");
            scanButton.setStyle("-fx-base: #FF9800; -fx-text-fill: white;");
        } else {
            log("Stopping scan...");
            wifiService.stopScan();
            scanButton.setText("Scan Networks");
            statusLabel.setText("Ready");
            scanButton.setStyle("-fx-base: #4CAF50; -fx-text-fill: white;");
        }
    }

    private void startAttack() {
        WifiNetwork selected = networkTable.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Attack " + selected.getEssid() + "?\nThis will launch Deauth and Crack sequence.", ButtonType.YES,
                ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            log("\n--- Starting Attack on " + selected.getEssid() + " ---");
            attackButton.setDisable(true);
            scanButton.setDisable(true);
            statusLabel.setText("Attacking: " + selected.getEssid());

            wifiService.attackNetwork(selected, new WifiService.AttackCallback() {
                @Override
                public void onProgress(String status) {
                    Platform.runLater(() -> {
                        log(status);
                        statusLabel.setText(status);
                    });
                }

                @Override
                public void onSuccess(String key) {
                    Platform.runLater(() -> {
                        log("SUCCESS: Key found! [" + key + "]");
                        Alert info = new Alert(Alert.AlertType.INFORMATION, "Success! Key: " + key);
                        info.show();
                        resetUI();
                    });
                }

                @Override
                public void onFailure(String reason) {
                    Platform.runLater(() -> {
                        log("FAILED: " + reason);
                        Alert err = new Alert(Alert.AlertType.ERROR, "Attack Failed: " + reason);
                        err.show();
                        resetUI();
                    });
                }
            });
        }
    }

    private void resetUI() {
        attackButton.setDisable(false);
        scanButton.setDisable(false);
        statusLabel.setText("Ready");
    }

    private void log(String msg) {
        logArea.appendText(msg + "\n");
    }

    public static void main(String[] args) {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        if (!isWindows) {
            try {
                System.out.println("Validating sudo access...");
                ProcessBuilder pb = new ProcessBuilder("sudo", "-v");
                pb.inheritIO();
                Process p = pb.start();
                int exitCode = p.waitFor();
                if (exitCode != 0) {
                    System.err.println("Sudo validation failed. Exiting.");
                    System.exit(1);
                }
                System.out.println("Sudo validated. Starting application...");
            } catch (Exception e) {
                System.err.println("Failed to validate sudo: " + e.getMessage());
                System.exit(1);
            }
        }
        launch(args);
    }

    private void openCommandWindow() {
        Stage cmdStage = new Stage();
        TextField cmdField = new TextField();
        cmdField.setPromptText("Enter command to run");
        Button runBtn = new Button("Run");
        TextArea outArea = new TextArea();
        outArea.setEditable(false);
        outArea.setStyle("-fx-font-family: 'Monospaced';");

        HBox inputRow = new HBox(8, cmdField, runBtn);
        inputRow.setPadding(new Insets(8));
        VBox root = new VBox(6, inputRow, outArea);
        root.setPadding(new Insets(8));

        runBtn.setOnAction(ae -> {
            String cmd = cmdField.getText();
            if (cmd == null || cmd.isEmpty())
                return;
            runBtn.setDisable(true);
            outArea.clear();
            new Thread(() -> {
                try {
                    boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                    ProcessBuilder pb;
                    if (isWindows) {
                        pb = new ProcessBuilder("cmd", "/c", cmd);
                    } else {
                        pb = new ProcessBuilder("bash", "-lc", cmd);
                    }
                    pb.redirectErrorStream(true);
                    Process p = pb.start();
                    try (InputStreamReader isr = new InputStreamReader(p.getInputStream())) {
                        char[] buf = new char[1024];
                        int read;
                        while ((read = isr.read(buf)) != -1) {
                            String chunk = new String(buf, 0, read);
                            Platform.runLater(() -> outArea.appendText(chunk));
                        }
                    }
                    int exit = p.waitFor();
                    Platform.runLater(() -> {
                        outArea.appendText("\nProcess exited with code: " + exit + "\n");
                        runBtn.setDisable(false);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        outArea.appendText("Error: " + ex.getMessage() + "\n");
                        runBtn.setDisable(false);
                    });
                }
            }).start();
        });

        Scene scene = new Scene(root, 700, 400);
        cmdStage.setTitle("Run Command");
        cmdStage.setScene(scene);
        cmdStage.initOwner(scanButton.getScene().getWindow());
        cmdStage.show();
    }

    private void openTerminal() {
        if (terminalStage != null && terminalStage.isShowing()) {
            terminalStage.toFront();
            return;
        }
        terminalStage = new Stage();
        terminalArea = new TextArea();
        terminalArea.setEditable(false);
        terminalArea.setStyle("-fx-control-inner-background: black; -fx-text-fill: #00ff00; -fx-font-family: 'Monospace';");
        terminalArea.setText("=== Terminal Log ===\n");
        
        VBox root = new VBox(terminalArea);
        VBox.setVgrow(terminalArea, Priority.ALWAYS);
        
        Scene scene = new Scene(root, 800, 500);
        terminalStage.setTitle("Terminal");
        terminalStage.setScene(scene);
        terminalStage.show();
    }
}
