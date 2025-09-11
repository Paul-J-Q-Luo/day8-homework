package com.example.demo.mapper;

import com.example.demo.dto.CompanyRequest;
import com.example.demo.dto.CompanyResponse;
import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Company;
import com.example.demo.entity.Employee;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CompanyMapper {
    public static CompanyResponse toResponse(Company company) {
        CompanyResponse companyResponse = new CompanyResponse();
        BeanUtils.copyProperties(company, companyResponse);

        if (company.getEmployees() != null) {
            List<EmployeeResponse> employeeResponses = company.getEmployees().stream()
                    .map(EmployeeMapper::toResponse)
                    .toList();
            companyResponse.setEmployeeResponses(employeeResponses);
        }

        return companyResponse;
    }

    public static List<CompanyResponse> toResponse(List<Company> companies) {
        return companies.stream().map(CompanyMapper::toResponse).toList();
    }

    public static Company toEntity(CompanyRequest companyRequest) {
        Company company = new Company();
        BeanUtils.copyProperties(companyRequest, company);
        if (companyRequest.getEmployeeRequests() != null) {
            List<Employee> employees = companyRequest.getEmployeeRequests().stream()
                    .map(EmployeeMapper::toEntity)
                    .toList();
            company.setEmployees(employees);
        }
        return company;
    }
}
