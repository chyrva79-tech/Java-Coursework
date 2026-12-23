package coursework.ui;

import java.util.Optional;
import java.util.function.Consumer;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import coursework.exception.DataAccessException;
import coursework.exception.RecordNotFoundException;
import coursework.exception.ValidationException;
import coursework.model.Department;

public final class DepartmentDialog {
    private DepartmentDialog() {
    }

    public static boolean show(Department existing, int suggestedNumber,
                               Consumer<Department> saver) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новий підрозділ" : "Редагування підрозділу");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField numberField = new TextField(String.valueOf(suggestedNumber));
        TextField nameField = new TextField();
        TextField locationField = new TextField();

        if (existing != null) {
            numberField.setText(String.valueOf(existing.getNumber()));
            numberField.setDisable(true);
            nameField.setText(existing.getName());
            locationField.setText(existing.getLocation() == null ? "" : existing.getLocation());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Номер:"), numberField);
        grid.addRow(1, new Label("Назва:"), nameField);
        grid.addRow(2, new Label("Місто:"), locationField);
        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Department department = new Department(
                        Fields.parseInt(numberField.getText(), "Номер"),
                        nameField.getText(),
                        locationField.getText());
                saver.accept(department);
            } catch (ValidationException | RecordNotFoundException | DataAccessException e) {
                Alerts.error(e.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> answer = dialog.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }
}
