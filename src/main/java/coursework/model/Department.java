package coursework.model;

import coursework.exception.ValidationException;

public class Department {
    public static final int MAX_NUMBER = 99;
    private static final int MAX_NAME_LENGTH = 14;
    private static final int MAX_LOCATION_LENGTH = 13;

    private int number;
    private String name;
    private String location;

    public Department(int number, String name, String location) {
        setNumber(number);
        setName(name);
        setLocation(location);
    }

    private Department() {
    }

    public static Department fromDatabase(int number, String name, String location) {
        Department department = new Department();
        department.number = number;
        department.name = name;
        department.location = location;
        return department;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        if (number < 1 || number > MAX_NUMBER) {
            throw new ValidationException("Номер підрозділу має бути від 1 до " + MAX_NUMBER);
        }
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Назва підрозділу не може бути порожньою");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Назва підрозділу не може бути довшою за "
                    + MAX_NAME_LENGTH + " символів");
        }
        this.name = name.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            this.location = null;
            return;
        }
        if (location.trim().length() > MAX_LOCATION_LENGTH) {
            throw new ValidationException("Назва міста не може бути довшою за "
                    + MAX_LOCATION_LENGTH + " символів");
        }
        this.location = location.trim();
    }

    @Override
    public String toString() {
        return number + " - " + name;
    }
}
