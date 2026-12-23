package coursework.service;

import java.util.ArrayList;

import coursework.dao.DepartmentDao;
import coursework.dao.EmployeeDao;
import coursework.exception.RecordNotFoundException;
import coursework.exception.ValidationException;
import coursework.model.Department;
import coursework.model.DepartmentSort;
import coursework.model.DepartmentSummary;

public class DepartmentService {
    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;

    public DepartmentService(DepartmentDao departmentDao, EmployeeDao employeeDao) {
        this.departmentDao = departmentDao;
        this.employeeDao = employeeDao;
    }

    public ArrayList<Department> getAll() {
        return departmentDao.findAll();
    }

    public ArrayList<DepartmentSummary> getSummaries(DepartmentSort sort) {
        if (sort == null) {
            throw new ValidationException("Не вибрано спосіб сортування");
        }
        return departmentDao.findSummaries(sort);
    }

    public int suggestNumber() {
        int next = departmentDao.nextNumber();
        return next > Department.MAX_NUMBER ? 1 : next;
    }

    public void add(Department department) {
        if (departmentDao.exists(department.getNumber())) {
            throw new ValidationException("Підрозділ з номером " + department.getNumber()
                    + " вже існує");
        }
        departmentDao.insert(department);
    }

    public void update(Department department) {
        if (departmentDao.update(department) == 0) {
            throw new RecordNotFoundException("Підрозділ з номером " + department.getNumber()
                    + " не знайдено. Можливо, його вже видалено");
        }
    }

    public void delete(Department department) {
        int count = employeeDao.countByDepartment(department.getNumber());

        if (count > 0) {
            throw new ValidationException("Не можна видалити підрозділ \"" + department.getName()
                    + "\": у ньому " + count + " працівник(ів). Спочатку переведіть"
                    + " або видаліть працівників");
        }
        if (departmentDao.delete(department.getNumber()) == 0) {
            throw new RecordNotFoundException("Підрозділ з номером " + department.getNumber()
                    + " не знайдено. Можливо, його вже видалено");
        }
    }
}
