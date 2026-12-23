package coursework.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;

import coursework.db.ConnectionManager;
import coursework.service.DepartmentService;
import coursework.service.EmployeeService;

public class MainView {
    private final ConnectionManager connectionManager;
    private final DepartmentsTab departmentsTab;
    private final EmployeesTab employeesTab;

    public MainView(ConnectionManager connectionManager, DepartmentService departmentService,
                    EmployeeService employeeService) {
        this.connectionManager = connectionManager;
        this.departmentsTab = new DepartmentsTab(departmentService, employeeService,
                this::refreshAll);
        this.employeesTab = new EmployeesTab(employeeService, departmentService,
                this::refreshAll);
    }

    public Scene createScene() {
        Label status = new Label("Користувач: " + connectionManager.getUser()
                + "   |   База даних: " + connectionManager.getDatabase());
        status.setPadding(new Insets(5, 10, 5, 10));

        TabPane tabPane = new TabPane(departmentsTab.getTab(), employeesTab.getTab());

        BorderPane root = new BorderPane();
        root.setTop(status);
        root.setCenter(tabPane);

        refreshAll();
        return new Scene(root, 1000, 650);
    }

    private void refreshAll() {
        departmentsTab.refresh();
        employeesTab.refresh();
    }
}
