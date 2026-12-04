package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.application.ApplyRequest;
import com.emyazici.jobportal.dto.application.CandidateApplicationDetail;
import com.emyazici.jobportal.dto.application.CandidateApplicationResponse;
import com.emyazici.jobportal.dto.application.EmployerApplicationDetail;
import com.emyazici.jobportal.dto.application.EmployerApplicationSummary;
import com.emyazici.jobportal.dto.application.StatusHistoryResponse;
import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;
import com.emyazici.jobportal.entity.ApplicationStatusHistory;
import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ConflictException;
import com.emyazici.jobportal.exception.ForbiddenException;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.repository.ApplicationRepository;
import com.emyazici.jobportal.repository.ApplicationStatusHistoryRepository;
import com.emyazici.jobportal.repository.JobRepository;
import com.emyazici.jobportal.repository.ResumeRepository;
import com.emyazici.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.emyazici.jobportal.service.TextUtils.clean;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final JobService jobService;
    private final ResumeService resumeService;

    public ApplicationService(ApplicationRepository applicationRepository,
                              ApplicationStatusHistoryRepository historyRepository, JobRepository jobRepository,
                              ResumeRepository resumeRepository, UserRepository userRepository,
                              JobService jobService, ResumeService resumeService) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.jobService = jobService;
        this.resumeService = resumeService;
    }

    // ---- Aday işlemleri ----

    // Başvuru ve ilk geçmiş satırı aynı transaction'da: biri yazılamazsa ikisi de geri alınır
    @Transactional
    public CandidateApplicationResponse apply(Long userId, ApplyRequest request) {
        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new ResourceNotFoundException("İlan bulunamadı"));
        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("Bu ilan başvuruya kapalı");
        }
        if (!resumeRepository.existsByUserId(userId)) {
            throw new BadRequestException("Önce özgeçmişinizi oluşturun");
        }
        // Asıl güvence DB'deki tekil kısıt; bu kontrol anlaşılır mesaj içindir
        if (applicationRepository.existsByUserIdAndJobId(userId, job.getId())) {
            throw new ConflictException("Bu ilana zaten başvurdunuz");
        }

        Application application = new Application();
        application.setUser(userRepository.getReferenceById(userId));
        application.setJob(job);
        application.setCoverLetter(clean(request.coverLetter()));
        applicationRepository.save(application);

        recordHistory(application, null, ApplicationStatus.APPLIED, userId);
        return CandidateApplicationResponse.from(application);
    }

    @Transactional(readOnly = true)
    public List<CandidateApplicationResponse> listMine(Long userId) {
        return applicationRepository.findByUserIdOrderByAppliedAtDesc(userId).stream()
                .map(CandidateApplicationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateApplicationDetail getMine(Long userId, Long applicationId) {
        Application application = getOwnedByCandidate(userId, applicationId);
        return CandidateApplicationDetail.from(application, history(applicationId));
    }

    // ---- İşveren işlemleri ----

    @Transactional(readOnly = true)
    public List<EmployerApplicationSummary> listForJob(Long userId, Long jobId) {
        jobService.getOwnedJob(userId, jobId);
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId).stream()
                .map(EmployerApplicationSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployerApplicationDetail getForEmployer(Long userId, Long applicationId) {
        return toEmployerDetail(getOwnedByEmployer(userId, applicationId));
    }

    // Aşama değişikliği ve geçmiş satırı tek transaction: biri başarısızsa ikisi de geri alınır
    @Transactional
    public EmployerApplicationDetail changeStatus(Long userId, Long applicationId, ApplicationStatus next) {
        Application application = getOwnedByEmployer(userId, applicationId);
        ApplicationStatus current = application.getStatus();
        if (current == next) {
            throw new BadRequestException("Başvuru zaten bu aşamada");
        }
        if (!current.canMoveTo(next)) {
            throw new ConflictException("Bu aşamadan seçilen aşamaya geçilemez");
        }

        application.setStatus(next);
        recordHistory(application, current, next, userId);
        return toEmployerDetail(application);
    }

    // ---- Yardımcılar ----

    // Kayıt yoksa 404, başka adayın ise 403
    private Application getOwnedByCandidate(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Başvuru bulunamadı"));
        if (!application.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Bu başvuru üzerinde işlem yetkiniz yok");
        }
        return application;
    }

    // Kayıt yoksa 404, başvurulan ilan başka işverenin ise 403
    private Application getOwnedByEmployer(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Başvuru bulunamadı"));
        if (!application.getJob().getCompany().getUser().getId().equals(userId)) {
            throw new ForbiddenException("Bu başvuru üzerinde işlem yetkiniz yok");
        }
        return application;
    }

    private void recordHistory(Application application, ApplicationStatus oldStatus,
                               ApplicationStatus newStatus, Long changedById) {
        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setApplication(application);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(userRepository.getReferenceById(changedById));
        historyRepository.save(history);
    }

    private List<StatusHistoryResponse> history(Long applicationId) {
        return historyRepository.findByApplicationIdOrderByChangedAtAscIdAsc(applicationId).stream()
                .map(StatusHistoryResponse::from)
                .toList();
    }

    private EmployerApplicationDetail toEmployerDetail(Application application) {
        return EmployerApplicationDetail.from(application,
                resumeService.findResumeOfUser(application.getUser().getId()),
                history(application.getId()));
    }
}
