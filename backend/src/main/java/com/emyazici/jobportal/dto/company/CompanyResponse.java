package com.emyazici.jobportal.dto.company;

import com.emyazici.jobportal.entity.Company;

public record CompanyResponse(Long id, String name, String description, String website, String location) {

    public static CompanyResponse from(Company company) {
        return new CompanyResponse(company.getId(), company.getName(), company.getDescription(),
                company.getWebsite(), company.getLocation());
    }
}
