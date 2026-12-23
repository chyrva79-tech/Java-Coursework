package coursework.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import coursework.exception.ValidationException;

public class Employee {
    public static final int MAX_NUMBER = 9999;
    private static final int MAX_NAME_LENGTH = 10;
    private static final int MAX_JOB_LENGTH = 9;
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999.99");

    private int number;
    private String name;
    private String job;
    private Integer managerNumber;
    private LocalDate hireDate;
    private BigDecimal salary;
    private BigDecimal commission;
    private Integer departmentNumber;
    private String managerName;
    private String departmentName;

    public Employee(int number, String name, String job, Integer managerNumber,
                    LocalDate hireDate, BigDecimal salary, BigDecimal commission,
                    Integer departmentNumber) {
        setNumber(number);
        setName(name);
        setJob(job);
        setManagerNumber(managerNumber);
        setHireDate(hireDate);
        setSalary(salary);
        setCommission(commission);
        setDepartmentNumber(departmentNumber);
    }

    private Employee() {
    }

    public static Employee fromDatabase(int number, String name, String job, Integer managerNumber,
                                        LocalDate hireDate, BigDecimal salary,
                                        BigDecimal commission, Integer departmentNumber) {
        Employee employee = new Employee();
        employee.number = number;
        employee.name = name;
        employee.job = job;
        employee.managerNumber = managerNumber;
        employee.hireDate = hireDate;
        employee.salary = salary;
        employee.commission = commission;
        employee.departmentNumber = departmentNumber;
        return employee;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        if (number < 1 || number > MAX_NUMBER) {
            throw new ValidationException("Табельний номер має бути від 1 до " + MAX_NUMBER);
        }
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = checkText(name, "Прізвище", MAX_NAME_LENGTH);
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = checkText(job, "Посада", MAX_JOB_LENGTH);
    }

    public Integer getManagerNumber() {
        return managerNumber;
    }

    public void setManagerNumber(Integer managerNumber) {
        if (managerNumber != null && managerNumber.intValue() == number) {
            throw new ValidationException("Працівник не може бути керівником сам собі");
        }
        this.managerNumber = managerNumber;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        if (hireDate == null) {
            throw new ValidationException("Вкажіть дату прийняття на роботу");
        }
        if (hireDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Дата прийняття не може бути в майбутньому");
        }
        this.hireDate = hireDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        if (salary == null) {
            throw new ValidationException("Вкажіть заробітну плату");
        }
        this.salary = checkMoney(salary, "Заробітна плата");
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public void setCommission(BigDecimal commission) {
        this.commission = commission == null ? null : checkMoney(commission, "Комісійні");
    }

    public Integer getDepartmentNumber() {
        return departmentNumber;
    }

    public void setDepartmentNumber(Integer departmentNumber) {
        if (departmentNumber == null) {
            throw new ValidationException("Оберіть підрозділ");
        }
        this.departmentNumber = departmentNumber;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    private static String checkText(String value, String field, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("Поле \"" + field + "\" не може бути порожнім");
        }
        if (value.trim().length() > maxLength) {
            throw new ValidationException("Поле \"" + field + "\" не може бути довшим за "
                    + maxLength + " символів");
        }
        return value.trim();
    }

    private static BigDecimal checkMoney(BigDecimal value, String field) {
        if (value.signum() < 0) {
            throw new ValidationException("Поле \"" + field + "\" не може бути від'ємним");
        }
        if (value.compareTo(MAX_MONEY) > 0) {
            throw new ValidationException("Поле \"" + field + "\" не може перевищувати "
                    + MAX_MONEY.toPlainString());
        }
        if (value.scale() > 2) {
            throw new ValidationException("Поле \"" + field
                    + "\" може мати не більше двох знаків після коми");
        }
        return value;
    }

    @Override
    public String toString() {
        return number + " - " + name;
    }
}
