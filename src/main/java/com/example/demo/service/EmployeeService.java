package com.example.demo.service;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Employee;
import com.example.demo.exception.InvalidActiveException;
import com.example.demo.exception.InvalidAgeException;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.repository.IEmployeeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    private final IEmployeeRepository employeeRepository;
//    private final EmployeeMapper employeeMapper;

    public EmployeeService(IEmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
//        this.employeeMapper = employeeMapper;
    }

    public List<EmployeeResponse> getEmployees(String gender, Integer page, Integer size) {
        if(gender == null) {
            if(page == null || size == null) {
                return EmployeeMapper.toResponse(employeeRepository.findAll());
            } else {
                Pageable pageable = PageRequest.of(page - 1, size);
                return EmployeeMapper.toResponse(employeeRepository.findAll(pageable).toList());
            }
        } else {
            if(page == null || size == null) {
                return EmployeeMapper.toResponse(employeeRepository.findEmployeesByGender(gender));
            } else {
                Pageable pageable = PageRequest.of(page - 1, size);
                return EmployeeMapper.toResponse(employeeRepository.findEmployeesByGender(gender, pageable));
            }
        }
    }

    public EmployeeResponse getEmployeeById(int id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        return EmployeeMapper.toResponse(employee.get());
    }

    public EmployeeResponse createEmployee(EmployeeRequest employeeDto) {
        Employee employee = EmployeeMapper.toEntity(employeeDto);
        if (employee.getAge() == null) {
            throw new InvalidAgeException("Employee age could not be null");
        }
        if (employee.getAge() < 18 || employee.getAge() > 65) {
            throw new InvalidAgeException("Employee age must be between 18 and 65");
        }
        if (employee.getAge() > 30 && employee.getSalary() < 20000) {
            throw new InvalidAgeException("Employees over 30 years of age (inclusive) with a salary below 20000 cannot be created.");
        }
        employee.setActive(true);
        return EmployeeMapper.toResponse(employeeRepository.save(employee));
    }

    public EmployeeResponse updateEmployee(int id, EmployeeRequest updatedEmployeeDto) {
        Employee updatedEmployee = EmployeeMapper.toEntity(updatedEmployeeDto);
        Optional<Employee> found = employeeRepository.findById(id);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        if (!found.get().isActive()) {
            throw new InvalidActiveException("Employee is not active with id: " + id);
        }
        updatedEmployee.setId(id);
        updatedEmployee.setActive(true);
        return EmployeeMapper.toResponse(employeeRepository.save(updatedEmployee));
    }

    public void deleteEmployee(int id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        employee.get().setActive(false);
        employeeRepository.save(employee.get());
    }
}
