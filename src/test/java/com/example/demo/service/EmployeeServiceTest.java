package com.example.demo.service;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidActiveException;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.repository.IEmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
class EmployeeServiceTest {
    @InjectMocks
    private EmployeeService employeeService;
    @Mock
    private IEmployeeRepository employeeRepository;

    @Test
    void should_return_employee_when_create_employee() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 20, "MALE", 20000.0);
        Employee savedEmployee = new Employee(1, "Tom", 20, "MALE", 20000.0, true);

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponse result = employeeService.createEmployee(employee);

        assertNotNull(result);
        verify(employeeRepository).save(argThat(e -> e.getName().equals(employee.getName())
                && e.getAge().equals(employee.getAge())
                && e.getGender().equals(employee.getGender())
                && e.getSalary().equals(employee.getSalary())
                && e.isActive()));
    }

    @Test
    void should_throw_exception_when_create_employee_age_less_than_18() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 15, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_create_employee_age_greater_than_65() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 75, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_create_employee_age_over_30_years_and_salary_less_than_20000() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 35, "MALE", 15000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_not_throw_exception_when_age_is_over_30_but_salary_is_greater_than_20000() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 35, "MALE", 25000.0);
        Employee savedEmployee = new Employee(1, "Tom", 35, "MALE", 25000.0, true);

        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        assertDoesNotThrow(() -> employeeService.createEmployee(employee));
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void should_not_throw_exception_when_age_is_30_or_less_and_salary_is_less_than_20000() {
        EmployeeRequest employee = new EmployeeRequest("Tom", 25, "MALE", 15000.0);
        when(employeeRepository.save(any(Employee.class))).thenReturn(new Employee());

        assertDoesNotThrow(() -> employeeService.createEmployee(employee));
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void should_return_employee_is_not_active_when_delete_employee() {
        Employee employee = new Employee(1, "Tom", 20, "MALE", 20000.0);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1);

        verify(employeeRepository).save(argThat(e -> !e.isActive()));
    }

    @Test
    void should_throw_exception_when_update_employee_is_not_active() throws Exception {
        EmployeeRequest update = new EmployeeRequest("Tom", 25, "MALE", 50000.0);
        Employee orignEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, false);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(orignEmployee));

        assertThrows(InvalidActiveException.class, () -> employeeService.updateEmployee(1, update));
    }

    @Test
    void should_update_employee_when_update_employee_is_active() throws Exception {
        Employee originalEmployee = new Employee(1, "Tom", 20, "MALE", 30000.0, true);
        EmployeeRequest update = new EmployeeRequest("Tom", 25, "MALE", 50000.0, true);
        Employee updatedEmployee = new Employee(1, "Tom", 25, "MALE", 50000.0, true);

        when(employeeRepository.findById(1)).thenReturn(Optional.of(originalEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        EmployeeResponse result = employeeService.updateEmployee(1, update);

        assertNotNull(result);
        verify(employeeRepository).save(argThat(e -> e.getName().equals(update.getName())
                && e.getAge().equals(update.getAge())
                && e.getGender().equals(update.getGender())
                && e.getSalary().equals(update.getSalary())
                && e.isActive()));
    }

    @Test
    void should_return_employee_list_when_get_employees_with_params() {
        List<Employee> mockEmployees = Collections.singletonList(new Employee(1, "Alice", 25, "FEMALE", 30000.0));
        when(employeeRepository.findEmployeesByGender("FEMALE", PageRequest.of(0, 10))).thenReturn(mockEmployees);

        List<EmployeeResponse> result = employeeService.getEmployees("FEMALE", 1, 10);

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getName());
        verify(employeeRepository).findEmployeesByGender("FEMALE", PageRequest.of(0, 10));
    }

    @Test
    void should_return_employee_when_get_employee_by_id_successfully() {
        Employee mockEmployee = new Employee(1, "Tom", 20, "MALE", 20000.0, true);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(mockEmployee));

        EmployeeResponse result = employeeService.getEmployeeById(1);

        assertNotNull(result);
        assertEquals("Tom", result.getName());
        verify(employeeRepository).findById(1);
    }

    @Test
    void should_throw_exception_when_get_employee_by_id_not_found() {
        when(employeeRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.getEmployeeById(1));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }

    @Test
    void should_throw_exception_when_create_employee_age_is_null() {
        EmployeeRequest employee = new EmployeeRequest("Tom", null, "MALE", 20000.0);

        assertThrows(InvalidAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_throw_exception_when_update_employee_not_found() {
        EmployeeRequest update = new EmployeeRequest("Tom", 25, "MALE", 50000.0);
        when(employeeRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.updateEmployee(1, update));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }

    @Test
    void should_throw_exception_when_delete_employee_not_found() {
        when(employeeRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> employeeService.deleteEmployee(1));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Employee not found with id: 1", exception.getReason());
    }
}