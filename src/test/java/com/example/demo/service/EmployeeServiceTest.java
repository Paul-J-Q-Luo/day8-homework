package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
class EmployeeServiceTest {
    @InjectMocks
    private EmployeeService employeeService;
    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    void should_return_employee_when_create_employee() {
        Employee employee = new Employee(null, "Tom", 20, "MALE", 20000.0);
        when(employeeRepository.createEmployee(any())).thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertEquals(employee, result);
        assertTrue(employee.isActive());
    }

    @Test
    void should_throw_exception_when_create_employee_age_less_than_18() {
        Employee employee = new Employee(null, "Tom", 15, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_create_employee_age_greater_than_65() {
        Employee employee = new Employee(null, "Tom", 75, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_create_employee_age_over_30_years_and_salary_less_than_20000() {
        Employee employee = new Employee(null, "Tom", 35, "MALE", 15000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }
}