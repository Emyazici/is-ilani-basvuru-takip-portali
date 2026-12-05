package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.admin.AdminJobResponse;
import com.emyazici.jobportal.dto.admin.AdminStatsResponse;
import com.emyazici.jobportal.dto.admin.AdminUserResponse;
import com.emyazici.jobportal.dto.admin.UserEnabledRequest;
import com.emyazici.jobportal.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// /api/admin/** yalnız ADMIN rolüne açık (SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public ApiResponse<AdminStatsResponse> stats() {
        return ApiResponse.success(adminService.stats());
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserResponse>> listUsers() {
        return ApiResponse.success(adminService.listUsers());
    }

    @PatchMapping("/users/{id}/enabled")
    public ApiResponse<AdminUserResponse> setEnabled(@PathVariable Long id,
                                                     @Valid @RequestBody UserEnabledRequest request) {
        AdminUserResponse user = adminService.setEnabled(id, request.enabled());
        return ApiResponse.success(user.enabled() ? "Kullanıcının engeli kaldırıldı" : "Kullanıcı engellendi", user);
    }

    @GetMapping("/jobs")
    public ApiResponse<List<AdminJobResponse>> listJobs() {
        return ApiResponse.success(adminService.listJobs());
    }

    @PatchMapping("/jobs/{id}/close")
    public ApiResponse<AdminJobResponse> closeJob(@PathVariable Long id) {
        return ApiResponse.success("İlan kapatıldı", adminService.closeJob(id));
    }
}
