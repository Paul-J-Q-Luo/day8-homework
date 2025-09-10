package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidActiveException;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getEmployees(String gender, Integer page, Integer size) {
        return employeeRepository.getEmployees(gender, page, size);
    }

    public Employee getEmployeeById(int id) {
        Employee employee = employeeRepository.getEmployeeById(id);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        return employee;
    }

    public Employee createEmployee(Employee employee) {
        if (employee.getAge() == null) {
            throw new InvalidAgeException("Employee age could not be null");
        }
        if (employee.getAge() < 18 || employee.getAge() > 65) {
            throw new InvalidAgeException("Employee age must be between 18 and 65");
        }
        if (employee.getAge() > 30 && employee.getSalary() < 20000) {
            throw new InvalidAgeException("Employees over 30 years of age (inclusive) with a salary below20000 cannot be created.");
        }
        employee.setActive(true);
        return employeeRepository.createEmployee(employee);
    }

    public void empty() {
        employeeRepository.empty();
    }

    public Employee updateEmployee(int id, Employee updatedEmployee) {
        Employee found = employeeRepository.getEmployeeById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        if (!found.isActive()) {
            throw new InvalidActiveException("Employee is not active with id: " + id);
        }
        return employeeRepository.updateEmployee(found, updatedEmployee);
    }

    public void deleteEmployee(int id) {
        Employee employee = employeeRepository.getEmployeeById(id);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        employee.setActive(false);
        employeeRepository.updateEmployee(employee, employee);
    }
}
