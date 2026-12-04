package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.application.ApplyRequest;
import com.emyazici.jobportal.dto.application.CandidateApplicationDetail;
import com.emyazici.jobportal.dto.application.CandidateApplicationResponse;
import com.emyazici.jobportal.dto.job.PublicJobDetail;
import com.emyazici.jobportal.service.ApplicationService;
import com.emyazici.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// /api/candidate/** yalnız CANDIDATE rolüne açık (SecurityConfig)
@RestController
@RequestMapping("/api/candidate")
public class CandidateApplicationController {

    private final ApplicationService applicationService;
    private final JobService jobService;

    public CandidateApplicationController(ApplicationService applicationService, JobService jobService) {
        this.applicationService = applicationService;
        this.jobService = jobService;
    }

    // Başvuru formu için ilan bilgisi; kapalı ilan 404 (form hiç açılmaz)
    @GetMapping("/jobs/{id}")
    public ApiResponse<PublicJobDetail> getOpenJob(@PathVariable Long id) {
        return ApiResponse.success(jobService.getOpenJob(id));
    }

    @PostMapping("/applications")
    public ResponseEntity<ApiResponse<CandidateApplicationResponse>> apply(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Başvurunuz alındı", applicationService.apply(userId(jwt), request)));
    }

    @GetMapping("/applications")
    public ApiResponse<List<CandidateApplicationResponse>> listMine(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(applicationService.listMine(userId(jwt)));
    }

    @GetMapping("/applications/{id}")
    public ApiResponse<CandidateApplicationDetail> getMine(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ApiResponse.success(applicationService.getMine(userId(jwt), id));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
