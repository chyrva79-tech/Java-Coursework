package coursework.model;

public class DepartmentSummary {
    private final Department department;
    private final int employeeCount;

    public DepartmentSummary(Department department, int employeeCount) {
        this.department = department;
        this.employeeCount = employeeCount;
    }

    public Department getDepartment() {
        return department;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }
}
