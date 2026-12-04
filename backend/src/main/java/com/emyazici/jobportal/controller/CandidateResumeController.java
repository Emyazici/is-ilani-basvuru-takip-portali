package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.resume.ExperienceRequest;
import com.emyazici.jobportal.dto.resume.ExperienceResponse;
import com.emyazici.jobportal.dto.resume.ResumeRequest;
import com.emyazici.jobportal.dto.resume.ResumeResponse;
import com.emyazici.jobportal.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// /api/candidate/** yalnız CANDIDATE rolüne açık (SecurityConfig)
@RestController
@RequestMapping("/api/candidate/resume")
public class CandidateResumeController {

    private final ResumeService resumeService;

    public CandidateResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping
    public ApiResponse<ResumeResponse> getMyResume(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(resumeService.getMyResume(userId(jwt)));
    }

    // Tek uç hem oluşturur hem günceller (kullanıcı başına tek özgeçmiş)
    @PutMapping
    public ApiResponse<ResumeResponse> saveMyResume(@AuthenticationPrincipal Jwt jwt,
                                                    @Valid @RequestBody ResumeRequest request) {
        return ApiResponse.success("Özgeçmiş kaydedildi", resumeService.saveMyResume(userId(jwt), request));
    }

    @GetMapping("/experiences/{id}")
    public ApiResponse<ExperienceResponse> getMyExperience(@AuthenticationPrincipal Jwt jwt,
                                                           @PathVariable Long id) {
        return ApiResponse.success(resumeService.getMyExperience(userId(jwt), id));
    }

    @PostMapping("/experiences")
    public ResponseEntity<ApiResponse<ExperienceResponse>> addExperience(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ExperienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Kayıt eklendi", resumeService.addExperience(userId(jwt), request)));
    }

    @PutMapping("/experiences/{id}")
    public ApiResponse<ExperienceResponse> updateExperience(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                            @Valid @RequestBody ExperienceRequest request) {
        return ApiResponse.success("Kayıt güncellendi", resumeService.updateExperience(userId(jwt), id, request));
    }

    @DeleteMapping("/experiences/{id}")
    public ApiResponse<Void> deleteExperience(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        resumeService.deleteExperience(userId(jwt), id);
        return ApiResponse.success("Kayıt silindi", null);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
