package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.remote.RemoteJobsResponse;
import com.emyazici.jobportal.service.RemoteJobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Remotive şartı: ilanlar girişsiz gösterilir (/api/public/** SecurityConfig'te permitAll)
@RestController
@RequestMapping("/api/public/remote-jobs")
public class PublicRemoteJobController {

    private final RemoteJobService remoteJobService;

    public PublicRemoteJobController(RemoteJobService remoteJobService) {
        this.remoteJobService = remoteJobService;
    }

    @GetMapping
    public ApiResponse<RemoteJobsResponse> search(@RequestParam(required = false) String q,
                                                  @RequestParam(required = false) String category) {
        return ApiResponse.success(remoteJobService.search(q, category));
    }
}
