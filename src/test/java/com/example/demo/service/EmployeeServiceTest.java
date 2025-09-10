package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
class EmployeeServiceTest {
    @InjectMocks
    private EmployeeService employeeService;
    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    void should_return_employee_when_create_employee() {
        Employee employee = new Employee(null, "Tom", 20, "MALE", 20000.0);
        assertFalse(employee.isActive());
        when(employeeRepository.createEmployee(any())).thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertEquals(employee, result);
        verify(employeeRepository).createEmployee(argThat(Employee::isActive));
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

    @Test
    void should_return_employee_is_not_active_when_delete_employee() {
        Employee employee = new Employee(1, "Tom", 20, "MALE", 20000.0);
        assertTrue(employee.isActive());
        when(employeeRepository.getEmployeeById(1)).thenReturn(employee);

        employeeService.deleteEmployee(1);

        verify(employeeRepository).updateEmployee(any(Employee.class), argThat(e -> !e.isActive()));
    }

    @Test
    void should_throw_exception_when_update_employee_is_not_active() throws Exception {
        Employee update = new Employee(1, "Tom", 25, "MALE", 50000.0);
        Employee orignEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, false);
        when(employeeRepository.getEmployeeById(1)).thenReturn(orignEmployee);

        assertThrows(ResponseStatusException.class, () -> employeeService.updateEmployee(1, update));
    }

    @Test
    void should_update_employee_when_update_employee_is_active() throws Exception {
        Employee update = new Employee(1, "Tom", 25, "MALE", 50000.0);
        Employee orignEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, true);
        when(employeeRepository.getEmployeeById(1)).thenReturn(orignEmployee);
        when(employeeRepository.updateEmployee(orignEmployee, update)).thenReturn(update);

        Employee result = employeeService.updateEmployee(1, update);

        assertEquals(update, result);
    }
}