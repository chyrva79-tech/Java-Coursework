package coursework.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import coursework.exception.DataAccessException;
import coursework.exception.RecordNotFoundException;
import coursework.exception.ValidationException;
import coursework.model.Department;
import coursework.model.Employee;

public final class EmployeeDialog {
    private static final String NO_MANAGER = "— без керівника —";

    private EmployeeDialog() {
    }

    public static boolean show(Employee existing, int suggestedNumber,
                               ArrayList<Employee> employees, ArrayList<Department> departments,
                               Consumer<Employee> saver) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новий працівник" : "Редагування працівника");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField numberField = new TextField(String.valueOf(suggestedNumber));
        TextField nameField = new TextField();
        TextField jobField = new TextField();
        DatePicker hireDatePicker = new DatePicker(LocalDate.now());
        TextField salaryField = new TextField();
        TextField commissionField = new TextField();

        ArrayList<String> managerTitles = new ArrayList<>();
        ArrayList<Integer> managerNumbers = new ArrayList<>();
        managerTitles.add(NO_MANAGER);
        managerNumbers.add(null);
        for (Employee employee : employees) {
            if (existing == null || employee.getNumber() != existing.getNumber()) {
                managerTitles.add(employee.toString());
                managerNumbers.add(Integer.valueOf(employee.getNumber()));
            }
        }
        ComboBox<String> managerBox = new ComboBox<>(FXCollections.observableArrayList(managerTitles));
        managerBox.getSelectionModel().select(0);

        ComboBox<Department> departmentBox = new ComboBox<>(
                FXCollections.observableArrayList(departments));
        departmentBox.setPromptText("Оберіть підрозділ");

        if (existing != null) {
            numberField.setText(String.valueOf(existing.getNumber()));
            numberField.setDisable(true);
            nameField.setText(existing.getName() == null ? "" : existing.getName());
            jobField.setText(existing.getJob() == null ? "" : existing.getJob());
            hireDatePicker.setValue(existing.getHireDate());
            salaryField.setText(Fields.money(existing.getSalary()));
            commissionField.setText(Fields.money(existing.getCommission()));

            int managerIndex = managerNumbers.indexOf(existing.getManagerNumber());
            managerBox.getSelectionModel().select(managerIndex < 0 ? 0 : managerIndex);

            for (Department department : departments) {
                if (existing.getDepartmentNumber() != null
                        && department.getNumber() == existing.getDepartmentNumber().intValue()) {
                    departmentBox.getSelectionModel().select(department);
                }
            }
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Табельний номер:"), numberField);
        grid.addRow(1, new Label("Прізвище:"), nameField);
        grid.addRow(2, new Label("Посада:"), jobField);
        grid.addRow(3, new Label("Керівник:"), managerBox);
        grid.addRow(4, new Label("Дата прийняття:"), hireDatePicker);
        grid.addRow(5, new Label("Заробітна плата:"), salaryField);
        grid.addRow(6, new Label("Комісійні:"), commissionField);
        grid.addRow(7, new Label("Підрозділ:"), departmentBox);
        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Department department = departmentBox.getValue();
                int managerIndex = managerBox.getSelectionModel().getSelectedIndex();

                Employee employee = new Employee(
                        Fields.parseInt(numberField.getText(), "Табельний номер"),
                        nameField.getText(),
                        jobField.getText(),
                        managerIndex < 0 ? null : managerNumbers.get(managerIndex),
                        readDate(hireDatePicker),
                        Fields.parseMoney(salaryField.getText(), "Заробітна плата", true),
                        Fields.parseMoney(commissionField.getText(), "Комісійні", false),
                        department == null ? null : Integer.valueOf(department.getNumber()));
                saver.accept(employee);
            } catch (ValidationException | RecordNotFoundException | DataAccessException e) {
                Alerts.error(e.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> answer = dialog.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    private static LocalDate readDate(DatePicker picker) {
        String text = picker.getEditor().getText();

        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        try {
            return picker.getConverter().fromString(text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException("Некоректна дата прийняття: " + text.trim());
        }
    }
}
