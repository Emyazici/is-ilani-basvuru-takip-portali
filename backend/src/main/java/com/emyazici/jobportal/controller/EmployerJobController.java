package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.job.JobRequest;
import com.emyazici.jobportal.dto.job.JobResponse;
import com.emyazici.jobportal.dto.job.JobStatusRequest;
import com.emyazici.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employer/jobs")
public class EmployerJobController {

    private final JobService jobService;

    public EmployerJobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ApiResponse<List<JobResponse>> listMyJobs(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(jobService.listMyJobs(userId(jwt)));
    }

    @GetMapping("/{id}")
    public ApiResponse<JobResponse> getMyJob(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ApiResponse.success(jobService.getMyJob(userId(jwt), id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobResponse>> create(@AuthenticationPrincipal Jwt jwt,
                                                           @Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("İlan oluşturuldu", jobService.create(userId(jwt), request)));
    }

    // PUT: ilanın tüm alanları formdan gelir
    @PutMapping("/{id}")
    public ApiResponse<JobResponse> update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                           @Valid @RequestBody JobRequest request) {
        return ApiResponse.success("İlan güncellendi", jobService.update(userId(jwt), id, request));
    }

    // PATCH: yalnız durum değişir (aç/kapat)
    @PatchMapping("/{id}/status")
    public ApiResponse<JobResponse> changeStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                 @Valid @RequestBody JobStatusRequest request) {
        return ApiResponse.success("İlan durumu güncellendi",
                jobService.changeStatus(userId(jwt), id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        jobService.delete(userId(jwt), id);
        return ApiResponse.success("İlan silindi", null);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
