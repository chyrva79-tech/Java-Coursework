package coursework.model;

public enum DepartmentSort {
    BY_NUMBER("За номером підрозділу", "d.deptno"),
    BY_COUNT_DESC("За кількістю працівників (спадання)", "employee_count DESC, d.deptno"),
    BY_COUNT_ASC("За кількістю працівників (зростання)", "employee_count ASC, d.deptno");

    private final String title;
    private final String orderBy;

    DepartmentSort(String title, String orderBy) {
        this.title = title;
        this.orderBy = orderBy;
    }

    public String getOrderBy() {
        return orderBy;
    }

    @Override
    public String toString() {
        return title;
    }
}
