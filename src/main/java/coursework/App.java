package coursework;

import javafx.application.Application;
import javafx.stage.Stage;

import coursework.dao.DepartmentDao;
import coursework.dao.EmployeeDao;
import coursework.db.ConnectionManager;
import coursework.service.DepartmentService;
import coursework.service.EmployeeService;
import coursework.ui.LoginView;
import coursework.ui.MainView;

public class App extends Application {
    private final ConnectionManager connectionManager = new ConnectionManager();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView(connectionManager, () -> showMainWindow(stage));

        stage.setTitle("Облік підрозділів і працівників");
        stage.setScene(loginView.createScene());
        stage.show();
    }

    private void showMainWindow(Stage stage) {
        DepartmentDao departmentDao = new DepartmentDao(connectionManager);
        EmployeeDao employeeDao = new EmployeeDao(connectionManager);
        DepartmentService departmentService = new DepartmentService(departmentDao, employeeDao);
        EmployeeService employeeService = new EmployeeService(employeeDao, departmentDao);

        MainView mainView = new MainView(connectionManager, departmentService, employeeService);
        stage.setScene(mainView.createScene());
        stage.centerOnScreen();
    }

    @Override
    public void stop() {
        connectionManager.close();
    }
}
