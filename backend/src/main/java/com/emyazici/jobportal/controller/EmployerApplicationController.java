package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.application.EmployerApplicationDetail;
import com.emyazici.jobportal.dto.application.EmployerApplicationSummary;
import com.emyazici.jobportal.dto.application.StatusUpdateRequest;
import com.emyazici.jobportal.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// /api/employer/** yalnız EMPLOYER rolüne açık (SecurityConfig)
@RestController
@RequestMapping("/api/employer")
public class EmployerApplicationController {

    private final ApplicationService applicationService;

    public EmployerApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/jobs/{jobId}/applications")
    public ApiResponse<List<EmployerApplicationSummary>> listForJob(@AuthenticationPrincipal Jwt jwt,
                                                                    @PathVariable Long jobId) {
        return ApiResponse.success(applicationService.listForJob(userId(jwt), jobId));
    }

    @GetMapping("/applications/{id}")
    public ApiResponse<EmployerApplicationDetail> getDetail(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ApiResponse.success(applicationService.getForEmployer(userId(jwt), id));
    }

    // PATCH: yalnız aşama değişir; geçmiş satırı aynı transaction'da yazılır
    @PatchMapping("/applications/{id}/status")
    public ApiResponse<EmployerApplicationDetail> changeStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                               @Valid @RequestBody StatusUpdateRequest request) {
        return ApiResponse.success("Başvuru aşaması güncellendi",
                applicationService.changeStatus(userId(jwt), id, request.status()));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
