package coursework.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import coursework.db.ConnectionManager;
import coursework.exception.DataAccessException;
import coursework.exception.ValidationException;

public class LoginView {
    private static final String DEFAULT_HOST = "db.tools.elearning.sumdu.edu.ua";
    private static final String DEFAULT_PORT = "5432";

    private final ConnectionManager connectionManager;
    private final Runnable onConnected;

    private final TextField hostField = new TextField(DEFAULT_HOST);
    private final TextField portField = new TextField(DEFAULT_PORT);
    private final TextField databaseField = new TextField();
    private final TextField userField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button connectButton = new Button("Підключитися");
    private final Label statusLabel = new Label();

    public LoginView(ConnectionManager connectionManager, Runnable onConnected) {
        this.connectionManager = connectionManager;
        this.onConnected = onConnected;
    }

    public Scene createScene() {
        Label title = new Label("Підключення до бази даних PostgreSQL");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Сервер:"), hostField);
        grid.addRow(1, new Label("Порт:"), portField);
        grid.addRow(2, new Label("База даних:"), databaseField);
        grid.addRow(3, new Label("Користувач:"), userField);
        grid.addRow(4, new Label("Пароль:"), passwordField);
        hostField.setPrefWidth(260);
        databaseField.setPromptText("наприклад, db_xxxxxxxx");

        connectButton.setDefaultButton(true);
        connectButton.setOnAction(event -> connect());

        VBox root = new VBox(15, title, grid, connectButton, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        return new Scene(root, 460, 380);
    }

    private void connect() {
        String host = hostField.getText().trim();
        String database = databaseField.getText().trim();
        String user = userField.getText().trim();
        String password = passwordField.getText();
        int port;

        try {
            if (host.isEmpty() || database.isEmpty() || user.isEmpty()) {
                throw new ValidationException("Заповніть сервер, базу даних і користувача");
            }
            port = Fields.parseInt(portField.getText(), "Порт");
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
            return;
        }

        connectButton.setDisable(true);
        statusLabel.setText("Підключення...");

        Thread thread = new Thread(() -> {
            try {
                connectionManager.connect(host, port, database, user, password);
                Platform.runLater(onConnected);
            } catch (DataAccessException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("");
                    connectButton.setDisable(false);
                    Alerts.error(e.getMessage());
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}
