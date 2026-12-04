package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.job.JobRequest;
import com.emyazici.jobportal.dto.job.JobResponse;
import com.emyazici.jobportal.dto.job.PublicJobDetail;
import com.emyazici.jobportal.dto.job.PublicJobSummary;
import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.entity.WorkType;
import com.emyazici.jobportal.exception.ConflictException;
import com.emyazici.jobportal.exception.ForbiddenException;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.repository.ApplicationRepository;
import com.emyazici.jobportal.repository.CompanyRepository;
import com.emyazici.jobportal.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.emyazici.jobportal.service.TextUtils.clean;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyService companyService;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository,
                      ApplicationRepository applicationRepository, CompanyService companyService) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.companyService = companyService;
    }

    // ---- Herkese açık okuma (Thymeleaf sayfaları); yalnız açık ilanlar ----

    @Transactional(readOnly = true)
    public List<PublicJobSummary> latestOpenJobs() {
        return jobRepository.findTop5ByStatusOrderByCreatedAtDesc(JobStatus.OPEN).stream()
                .map(PublicJobSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PublicJobSummary> searchOpenJobs(String keyword, WorkType workType) {
        return jobRepository.search(JobStatus.OPEN, clean(keyword), workType).stream()
                .map(PublicJobSummary::from)
                .toList();
    }

    // Kapalı ilan da "bulunamadı" sayılır
    @Transactional(readOnly = true)
    public PublicJobDetail getOpenJob(Long jobId) {
        return jobRepository.findByIdAndStatus(jobId, JobStatus.OPEN)
                .map(PublicJobDetail::from)
                .orElseThrow(() -> new ResourceNotFoundException("İlan bulunamadı"));
    }

    // ---- İşveren işlemleri ----

    @Transactional(readOnly = true)
    public List<JobResponse> listMyJobs(Long userId) {
        // Profili olmayan işverenin ilanı da yoktur
        return companyRepository.findByUserId(userId)
                .map(company -> jobRepository.findByCompanyIdOrderByCreatedAtDesc(company.getId()).stream()
                        .map(JobResponse::from)
                        .toList())
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public JobResponse getMyJob(Long userId, Long jobId) {
        return JobResponse.from(getOwnedJob(userId, jobId));
    }

    @Transactional
    public JobResponse create(Long userId, JobRequest request) {
        Job job = new Job();
        job.setCompany(companyService.getCompanyOfUser(userId));
        applyRequest(job, request);
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(Long userId, Long jobId, JobRequest request) {
        Job job = getOwnedJob(userId, jobId);
        applyRequest(job, request);
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse changeStatus(Long userId, Long jobId, JobStatus status) {
        Job job = getOwnedJob(userId, jobId);
        job.setStatus(status);
        return JobResponse.from(job);
    }

    // Başvurusu olan ilan silinmez; adayın başvuru geçmişi kaybolmasın diye kapatılır
    @Transactional
    public void delete(Long userId, Long jobId) {
        Job job = getOwnedJob(userId, jobId);
        if (applicationRepository.existsByJobId(jobId)) {
            throw new ConflictException("Bu ilana başvuru yapılmış; silmek yerine ilanı kapatın");
        }
        jobRepository.delete(job);
    }

    // Sahiplik kontrolü tek yerde: ilan yoksa 404, başka işverenin ise 403.
    // URL kuralı yalnız rolü bilir; "ilan kimin" sorusu veriye bakmayı gerektirir.
    // Başvuru servisi de kullanır; çağıranın transaction'ı içinde çalışır.
    public Job getOwnedJob(Long userId, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("İlan bulunamadı"));
        if (!job.getCompany().getUser().getId().equals(userId)) {
            throw new ForbiddenException("Bu ilan üzerinde işlem yetkiniz yok");
        }
        return job;
    }

    private void applyRequest(Job job, JobRequest request) {
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setLocation(clean(request.location()));
        job.setWorkType(request.workType());
        job.setSalaryRange(clean(request.salaryRange()));
    }
}
