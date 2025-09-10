package com.example.demo.repository;

import com.example.demo.entity.Company;
import com.example.demo.entity.Employee;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Repository
public class CompanyRepository {
    private final List<Company> companies = new ArrayList<>();

    public List<Company> getCompanies(Integer page, Integer size) {
        Stream<Company> stream = companies.stream();
        if (page != null && size != null) {
            stream = stream.skip((long) (page - 1) * size).limit(size);
        }
        return stream.toList();
    }

    public Company getCompanyById(int id) {
        return companies.stream()
                .filter(company -> company.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public Company createCompany(Company company) {
        company.setId(companies.size() + 1);
        companies.add(company);
        return company;
    }


    public void empty() {
        companies.clear();
    }

    public Company updateCompany(Company orignCompany, Company updatedCompany) {
        orignCompany.setName(updatedCompany.getName());
        return orignCompany;
    }

    public boolean deleteCompany(Company company) {
        return companies.remove(company);
    }
}
