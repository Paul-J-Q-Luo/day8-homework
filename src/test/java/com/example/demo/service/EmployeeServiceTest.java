package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidActiveException;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class EmployeeServiceTest {
    @InjectMocks
    private EmployeeService employeeService;
    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    void should_return_employee_when_create_employee() {
        Employee employee = new Employee(1, "Tom", 20, "MALE", 20000.0);
        assertFalse(employee.isActive());

        employeeService.createEmployee(employee);

        verify(employeeRepository).createEmployee(argThat(e -> e.getName().equals(employee.getName())
                && e.getAge().equals(employee.getAge())
                && e.getGender().equals(employee.getGender())
                && e.getSalary().equals(employee.getSalary())
                && e.isActive()));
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
    void should_not_throw_exception_when_age_is_over_30_but_salary_is_greater_than_20000() {
        Employee employee = new Employee(null, "Tom", 35, "MALE", 25000.0);

        assertDoesNotThrow(() -> employeeService.createEmployee(employee));
        verify(employeeRepository).createEmployee(any(Employee.class));
    }

    @Test
    void should_not_throw_exception_when_age_is_30_or_less_and_salary_is_less_than_20000() {
        Employee employee = new Employee(null, "Tom", 25, "MALE", 15000.0);

        assertDoesNotThrow(() -> employeeService.createEmployee(employee));
        verify(employeeRepository).createEmployee(any(Employee.class));
    }

    @Test
    void should_call_repository_empty_when_empty_method_is_called() {
        employeeService.empty();

        verify(employeeRepository, times(1)).empty();
    }

    @Test
    void should_return_employee_is_not_active_when_delete_employee() {
        Employee employee = new Employee(1, "Tom", 20, "MALE", 20000.0);
        when(employeeRepository.getEmployeeById(1)).thenReturn(employee);

        employeeService.deleteEmployee(1);

        verify(employeeRepository).updateEmployee(any(Employee.class), argThat(e -> !e.isActive()));
    }

    @Test
    void should_throw_exception_when_update_employee_is_not_active() throws Exception {
        Employee update = new Employee(1, "Tom", 25, "MALE", 50000.0);
        Employee orignEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, false);
        when(employeeRepository.getEmployeeById(1)).thenReturn(orignEmployee);

        assertThrows(InvalidActiveException.class, () -> employeeService.updateEmployee(1, update));
    }

    @Test
    void should_update_employee_when_update_employee_is_active() throws Exception {
        Employee orignEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, true);
        Employee update = new Employee(1, "Tom", 25, "MALE", 50000.0, true);
        when(employeeRepository.getEmployeeById(1)).thenReturn(orignEmployee);

        employeeService.updateEmployee(1, update);

        verify(employeeRepository).updateEmployee(any(Employee.class), argThat(e -> e.getName().equals(update.getName())
                && e.getAge().equals(update.getAge())
                && e.getGender().equals(update.getGender())
                && e.getSalary().equals(update.getSalary())
                && e.isActive()));
    }

    @Test
    void should_return_employee_list_when_get_employees_with_params() {
        List<Employee> mockEmployees = Collections.singletonList(new Employee(1, "Alice", 25, "FEMALE", 30000.0));
        when(employeeRepository.getEmployees("FEMALE", 0, 10)).thenReturn(mockEmployees);

        List<Employee> result = employeeService.getEmployees("FEMALE", 0, 10);

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getName());
        verify(employeeRepository).getEmployees("FEMALE", 0, 10);
    }

    @Test
    void should_return_employee_when_get_employee_by_id_successfully() {
        Employee mockEmployee = new Employee(1, "Tom", 20, "MALE", 20000.0, true);
        when(employeeRepository.getEmployeeById(1)).thenReturn(mockEmployee);

        Employee result = employeeService.getEmployeeById(1);

        assertNotNull(result);
        assertEquals("Tom", result.getName());
        verify(employeeRepository).getEmployeeById(1);
    }

    @Test
    void should_throw_exception_when_get_employee_by_id_not_found() {
        when(employeeRepository.getEmployeeById(1)).thenReturn(null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.getEmployeeById(1));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }

    @Test
    void should_throw_exception_when_create_employee_age_is_null() {
        Employee employee = new Employee(null, "Tom", null, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_update_employee_not_found() {
        Employee update = new Employee(1, "Tom", 25, "MALE", 50000.0);
        when(employeeRepository.getEmployeeById(1)).thenReturn(null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.updateEmployee(1, update));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }

    @Test
    void should_throw_exception_when_delete_employee_not_found() {
        when(employeeRepository.getEmployeeById(1)).thenReturn(null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.deleteEmployee(1));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }
}