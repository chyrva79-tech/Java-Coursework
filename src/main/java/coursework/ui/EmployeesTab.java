package coursework.ui;

import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import coursework.exception.DataAccessException;
import coursework.exception.RecordNotFoundException;
import coursework.exception.ValidationException;
import coursework.model.Department;
import coursework.model.Employee;
import coursework.service.DepartmentService;
import coursework.service.EmployeeService;

public class EmployeesTab {
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final Runnable onDataChanged;

    private final TableView<Employee> table = new TableView<>();
    private final Label countLabel = new Label();
    private final Tab tab = new Tab("Працівники");

    public EmployeesTab(EmployeeService employeeService, DepartmentService departmentService,
                        Runnable onDataChanged) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.onDataChanged = onDataChanged;
        build();
    }

    public Tab getTab() {
        return tab;
    }

    public void refresh() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        int selectedNumber = selected == null ? -1 : selected.getNumber();

        try {
            ArrayList<Employee> employees = employeeService.getAll();
            table.setItems(FXCollections.observableArrayList(employees));
            countLabel.setText("Усього працівників: " + employees.size());

            for (Employee employee : employees) {
                if (employee.getNumber() == selectedNumber) {
                    table.getSelectionModel().select(employee);
                }
            }
        } catch (DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }

    private void build() {
        Button addButton = new Button("Додати");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button refreshButton = new Button("Оновити");
        addButton.setOnAction(event -> addEmployee());
        editButton.setOnAction(event -> editEmployee());
        deleteButton.setOnAction(event -> deleteEmployee());
        refreshButton.setOnAction(event -> refresh());

        HBox toolbar = new HBox(10, addButton, editButton, deleteButton, refreshButton);

        table.getColumns().add(Fields.column("Таб. №",
                (Employee e) -> Integer.valueOf(e.getNumber()), 70));
        table.getColumns().add(Fields.column("Прізвище",
                (Employee e) -> e.getName(), 130));
        table.getColumns().add(Fields.column("Посада",
                (Employee e) -> e.getJob(), 120));
        table.getColumns().add(Fields.column("Керівник",
                (Employee e) -> e.getManagerName(), 120));
        table.getColumns().add(Fields.column("Дата прийняття",
                (Employee e) -> e.getHireDate(), 120));
        table.getColumns().add(Fields.column("Заробітна плата",
                (Employee e) -> e.getSalary(), 120));
        table.getColumns().add(Fields.column("Комісійні",
                (Employee e) -> e.getCommission(), 100));
        table.getColumns().add(Fields.column("Підрозділ",
                (Employee e) -> e.getDepartmentName(), 140));
        table.setPlaceholder(new Label("Працівників немає"));

        VBox root = new VBox(10, toolbar, table, countLabel);
        root.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(root);
        tab.setClosable(false);
    }

    private void addEmployee() {
        try {
            int number = employeeService.suggestNumber();
            ArrayList<Employee> employees = employeeService.getAll();
            ArrayList<Department> departments = departmentService.getAll();

            if (EmployeeDialog.show(null, number, employees, departments, employeeService::add)) {
                onDataChanged.run();
            }
        } catch (DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }

    private void editEmployee() {
        Employee selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alerts.info("Оберіть працівника для редагування");
            return;
        }

        try {
            ArrayList<Employee> employees = employeeService.getAll();
            ArrayList<Department> departments = departmentService.getAll();

            if (EmployeeDialog.show(selected, selected.getNumber(), employees, departments,
                    employeeService::update)) {
                onDataChanged.run();
            }
        } catch (DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }

    private void deleteEmployee() {
        Employee selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alerts.info("Оберіть працівника для видалення");
            return;
        }
        if (!Alerts.confirm("Видалити працівника " + selected.getName() + "?")) {
            return;
        }

        try {
            employeeService.delete(selected);
            onDataChanged.run();
            Alerts.info("Працівника видалено");
        } catch (ValidationException | RecordNotFoundException | DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }
}
