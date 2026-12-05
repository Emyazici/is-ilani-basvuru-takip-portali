package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.admin.AdminJobResponse;
import com.emyazici.jobportal.dto.admin.AdminStatsResponse;
import com.emyazici.jobportal.dto.admin.AdminUserResponse;
import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.repository.ApplicationRepository;
import com.emyazici.jobportal.repository.JobRepository;
import com.emyazici.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Yönetici denetimi: kullanıcıları ve ilanları listeleme, kullanıcı engelleme, ilan kapatma
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final RefreshTokenService refreshTokenService;

    public AdminService(UserRepository userRepository, JobRepository jobRepository,
                        ApplicationRepository applicationRepository, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        return new AdminStatsResponse(
                userRepository.countByRole(Role.CANDIDATE),
                userRepository.countByRole(Role.EMPLOYER),
                userRepository.countByRole(Role.ADMIN),
                jobRepository.countByStatus(JobStatus.OPEN),
                jobRepository.countByStatus(JobStatus.CLOSED),
                applicationRepository.count());
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    // Engellenen kullanıcı giriş yapamaz, refresh token'ı iptal edilir. Elindeki access token
    // süresi dolana kadar (en fazla 15 dk) geçerli kalır: her istekte DB'ye bakılmaz (stateless JWT).
    @Transactional
    public AdminUserResponse setEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        // Yönetici kendini de kapsar: panelden kilitlenip dışarıda kalınmasın
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Yönetici hesapları engellenemez");
        }
        user.setEnabled(enabled);
        if (!enabled) {
            refreshTokenService.revokeAllOf(userId);
        }
        return AdminUserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<AdminJobResponse> listJobs() {
        return jobRepository.findAllForAdmin();
    }

    // Yönetici uygunsuz ilanı yayından kaldırır; açamaz ve silemez
    @Transactional
    public AdminJobResponse closeJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("İlan bulunamadı"));
        if (job.getStatus() == JobStatus.CLOSED) {
            throw new BadRequestException("İlan zaten kapalı");
        }
        job.setStatus(JobStatus.CLOSED);
        return new AdminJobResponse(job.getId(), job.getTitle(), job.getCompany().getName(), job.getStatus(),
                job.getCreatedAt(), applicationRepository.countByJobId(jobId));
    }
}
