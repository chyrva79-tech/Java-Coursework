package coursework.service;

import java.util.ArrayList;

import coursework.dao.DepartmentDao;
import coursework.dao.EmployeeDao;
import coursework.exception.RecordNotFoundException;
import coursework.exception.ValidationException;
import coursework.model.Employee;

public class EmployeeService {
    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;

    public EmployeeService(EmployeeDao employeeDao, DepartmentDao departmentDao) {
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;
    }

    public ArrayList<Employee> getAll() {
        return employeeDao.findAll();
    }

    public ArrayList<Employee> getByDepartment(int departmentNumber) {
        return employeeDao.findByDepartment(departmentNumber);
    }

    public int suggestNumber() {
        int next = employeeDao.nextNumber();
        return next > Employee.MAX_NUMBER ? 1 : next;
    }

    public void add(Employee employee) {
        if (employeeDao.exists(employee.getNumber())) {
            throw new ValidationException("Працівник з табельним номером "
                    + employee.getNumber() + " вже існує");
        }
        checkReferences(employee);
        employeeDao.insert(employee);
    }

    public void update(Employee employee) {
        checkReferences(employee);
        if (employeeDao.update(employee) == 0) {
            throw new RecordNotFoundException("Працівника з номером " + employee.getNumber()
                    + " не знайдено. Можливо, його вже видалено");
        }
    }

    public void delete(Employee employee) {
        int subordinates = employeeDao.countSubordinates(employee.getNumber());

        if (subordinates > 0) {
            throw new ValidationException("Не можна видалити працівника " + employee.getName()
                    + ": він є керівником для " + subordinates
                    + " працівник(ів). Спочатку змініть їм керівника");
        }
        if (employeeDao.delete(employee.getNumber()) == 0) {
            throw new RecordNotFoundException("Працівника з номером " + employee.getNumber()
                    + " не знайдено. Можливо, його вже видалено");
        }
    }

    private void checkReferences(Employee employee) {
        if (!departmentDao.exists(employee.getDepartmentNumber().intValue())) {
            throw new ValidationException("Підрозділ з номером "
                    + employee.getDepartmentNumber() + " не існує");
        }
        if (employee.getManagerNumber() != null
                && !employeeDao.exists(employee.getManagerNumber().intValue())) {
            throw new ValidationException("Керівника з номером "
                    + employee.getManagerNumber() + " не існує");
        }
    }
}
