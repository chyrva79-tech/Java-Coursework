package coursework.ui;

import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import coursework.model.DepartmentSort;
import coursework.model.DepartmentSummary;
import coursework.model.Employee;
import coursework.service.DepartmentService;
import coursework.service.EmployeeService;

public class DepartmentsTab {
    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final Runnable onDataChanged;

    private final TableView<DepartmentSummary> departmentTable = new TableView<>();
    private final TableView<Employee> employeeTable = new TableView<>();
    private final ComboBox<DepartmentSort> sortBox = new ComboBox<>(
            FXCollections.observableArrayList(DepartmentSort.values()));
    private final Label employeesTitle = new Label();
    private final Tab tab = new Tab("Підрозділи");

    public DepartmentsTab(DepartmentService departmentService, EmployeeService employeeService,
                          Runnable onDataChanged) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
        this.onDataChanged = onDataChanged;
        build();
    }

    public Tab getTab() {
        return tab;
    }

    public void refresh() {
        DepartmentSummary selected = departmentTable.getSelectionModel().getSelectedItem();
        int selectedNumber = selected == null ? -1 : selected.getDepartment().getNumber();

        try {
            ArrayList<DepartmentSummary> summaries =
                    departmentService.getSummaries(sortBox.getValue());
            departmentTable.setItems(FXCollections.observableArrayList(summaries));

            for (DepartmentSummary summary : summaries) {
                if (summary.getDepartment().getNumber() == selectedNumber) {
                    departmentTable.getSelectionModel().select(summary);
                }
            }
        } catch (ValidationException | DataAccessException e) {
            Alerts.error(e.getMessage());
        }
        showEmployees();
    }

    private void build() {
        sortBox.getSelectionModel().select(DepartmentSort.BY_NUMBER);
        sortBox.setOnAction(event -> refresh());

        Button addButton = new Button("Додати");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button refreshButton = new Button("Оновити");
        addButton.setOnAction(event -> addDepartment());
        editButton.setOnAction(event -> editDepartment());
        deleteButton.setOnAction(event -> deleteDepartment());
        refreshButton.setOnAction(event -> refresh());

        HBox toolbar = new HBox(10, new Label("Сортування:"), sortBox,
                addButton, editButton, deleteButton, refreshButton);

        departmentTable.getColumns().add(Fields.column("№",
                (DepartmentSummary s) -> Integer.valueOf(s.getDepartment().getNumber()), 60));
        departmentTable.getColumns().add(Fields.column("Назва",
                (DepartmentSummary s) -> s.getDepartment().getName(), 200));
        departmentTable.getColumns().add(Fields.column("Місто",
                (DepartmentSummary s) -> s.getDepartment().getLocation(), 180));
        departmentTable.getColumns().add(Fields.column("Кількість працівників",
                (DepartmentSummary s) -> Integer.valueOf(s.getEmployeeCount()), 170));
        departmentTable.setPlaceholder(new Label("Підрозділів немає"));
        departmentTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showEmployees());

        employeeTable.getColumns().add(Fields.column("Таб. №",
                (Employee e) -> Integer.valueOf(e.getNumber()), 70));
        employeeTable.getColumns().add(Fields.column("Прізвище",
                (Employee e) -> e.getName(), 160));
        employeeTable.getColumns().add(Fields.column("Посада",
                (Employee e) -> e.getJob(), 140));
        employeeTable.getColumns().add(Fields.column("Дата прийняття",
                (Employee e) -> e.getHireDate(), 130));
        employeeTable.getColumns().add(Fields.column("Заробітна плата",
                (Employee e) -> e.getSalary(), 130));
        employeeTable.setPlaceholder(new Label("Немає працівників для відображення"));

        employeesTitle.setStyle("-fx-font-weight: bold;");

        VBox root = new VBox(10, toolbar, departmentTable, employeesTitle, employeeTable);
        root.setPadding(new Insets(10));
        VBox.setVgrow(departmentTable, Priority.ALWAYS);
        VBox.setVgrow(employeeTable, Priority.ALWAYS);

        tab.setContent(root);
        tab.setClosable(false);
    }

    private void showEmployees() {
        DepartmentSummary selected = departmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            employeesTitle.setText("Оберіть підрозділ, щоб побачити його працівників");
            employeeTable.getItems().clear();
            return;
        }

        Department department = selected.getDepartment();
        try {
            ArrayList<Employee> employees = employeeService.getByDepartment(department.getNumber());
            employeeTable.setItems(FXCollections.observableArrayList(employees));
            employeesTitle.setText("Працівники підрозділу \"" + department.getName()
                    + "\": " + employees.size());
        } catch (DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }

    private void addDepartment() {
        try {
            int number = departmentService.suggestNumber();
            if (DepartmentDialog.show(null, number, departmentService::add)) {
                onDataChanged.run();
            }
        } catch (DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }

    private void editDepartment() {
        DepartmentSummary selected = departmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alerts.info("Оберіть підрозділ для редагування");
            return;
        }
        if (DepartmentDialog.show(selected.getDepartment(), selected.getDepartment().getNumber(),
                departmentService::update)) {
            onDataChanged.run();
        }
    }

    private void deleteDepartment() {
        DepartmentSummary selected = departmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alerts.info("Оберіть підрозділ для видалення");
            return;
        }

        Department department = selected.getDepartment();
        if (!Alerts.confirm("Видалити підрозділ \"" + department.getName() + "\"?")) {
            return;
        }

        try {
            departmentService.delete(department);
            onDataChanged.run();
            Alerts.info("Підрозділ видалено");
        } catch (ValidationException | RecordNotFoundException | DataAccessException e) {
            Alerts.error(e.getMessage());
        }
    }
}
