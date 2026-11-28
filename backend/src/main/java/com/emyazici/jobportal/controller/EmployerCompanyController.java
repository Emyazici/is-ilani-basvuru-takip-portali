package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.company.CompanyRequest;
import com.emyazici.jobportal.dto.company.CompanyResponse;
import com.emyazici.jobportal.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// /api/employer/** yalnız EMPLOYER rolüne açık (SecurityConfig)
@RestController
@RequestMapping("/api/employer/company")
public class EmployerCompanyController {

    private final CompanyService companyService;

    public EmployerCompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public ApiResponse<CompanyResponse> getMyCompany(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(companyService.getMyCompany(userId(jwt)));
    }

    // Tek uç hem oluşturur hem günceller (kullanıcı başına tek şirket)
    @PutMapping
    public ApiResponse<CompanyResponse> saveMyCompany(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody CompanyRequest request) {
        return ApiResponse.success("Şirket profili kaydedildi", companyService.saveMyCompany(userId(jwt), request));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
