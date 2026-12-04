package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.resume.ExperienceRequest;
import com.emyazici.jobportal.dto.resume.ExperienceResponse;
import com.emyazici.jobportal.dto.resume.ResumeRequest;
import com.emyazici.jobportal.dto.resume.ResumeResponse;
import com.emyazici.jobportal.entity.Resume;
import com.emyazici.jobportal.entity.ResumeExperience;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ForbiddenException;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.repository.ResumeExperienceRepository;
import com.emyazici.jobportal.repository.ResumeRepository;
import com.emyazici.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.emyazici.jobportal.service.TextUtils.clean;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeExperienceRepository experienceRepository;
    private final UserRepository userRepository;

    public ResumeService(ResumeRepository resumeRepository, ResumeExperienceRepository experienceRepository,
                         UserRepository userRepository) {
        this.resumeRepository = resumeRepository;
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
    }

    // ---- Özgeçmiş ----

    @Transactional(readOnly = true)
    public ResumeResponse getMyResume(Long userId) {
        Resume resume = resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Özgeçmiş henüz oluşturulmadı"));
        return toResponse(resume);
    }

    // İşveren başvuru detayında adayın güncel özgeçmişini görür; yoksa null
    @Transactional(readOnly = true)
    public ResumeResponse findResumeOfUser(Long userId) {
        return resumeRepository.findByUserId(userId).map(this::toResponse).orElse(null);
    }

    // Kullanıcı başına tek özgeçmiş: yoksa oluşturulur, varsa güncellenir
    @Transactional
    public ResumeResponse saveMyResume(Long userId, ResumeRequest request) {
        Resume resume = resumeRepository.findByUserId(userId).orElseGet(() -> {
            Resume created = new Resume();
            created.setUser(userRepository.getReferenceById(userId));
            return created;
        });

        resume.setTitle(request.title().trim());
        resume.setSummary(clean(request.summary()));
        resume.setPhone(clean(request.phone()));
        resume.setSkills(clean(request.skills()));
        return toResponse(resumeRepository.save(resume));
    }

    // ---- Deneyim ve eğitim ----

    @Transactional(readOnly = true)
    public ExperienceResponse getMyExperience(Long userId, Long experienceId) {
        return ExperienceResponse.from(getOwnedExperience(userId, experienceId));
    }

    @Transactional
    public ExperienceResponse addExperience(Long userId, ExperienceRequest request) {
        Resume resume = resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Önce özgeçmişinizi oluşturun"));
        ResumeExperience experience = new ResumeExperience();
        experience.setResume(resume);
        applyRequest(experience, request);
        return ExperienceResponse.from(experienceRepository.save(experience));
    }

    @Transactional
    public ExperienceResponse updateExperience(Long userId, Long experienceId, ExperienceRequest request) {
        ResumeExperience experience = getOwnedExperience(userId, experienceId);
        applyRequest(experience, request);
        return ExperienceResponse.from(experience);
    }

    @Transactional
    public void deleteExperience(Long userId, Long experienceId) {
        experienceRepository.delete(getOwnedExperience(userId, experienceId));
    }

    // Sahiplik kontrolü tek yerde: kayıt yoksa 404, başka adayın ise 403
    private ResumeExperience getOwnedExperience(Long userId, Long experienceId) {
        ResumeExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Kayıt bulunamadı"));
        if (!experience.getResume().getUser().getId().equals(userId)) {
            throw new ForbiddenException("Bu kayıt üzerinde işlem yetkiniz yok");
        }
        return experience;
    }

    private void applyRequest(ResumeExperience experience, ExperienceRequest request) {
        if (request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("Bitiş tarihi başlangıç tarihinden önce olamaz");
        }
        experience.setType(request.type());
        experience.setTitle(request.title().trim());
        experience.setOrganization(request.organization().trim());
        experience.setStartDate(request.startDate());
        experience.setEndDate(request.endDate());
        experience.setDescription(clean(request.description()));
    }

    private ResumeResponse toResponse(Resume resume) {
        List<ExperienceResponse> experiences = resume.getId() == null ? List.of()
                : experienceRepository.findByResumeIdOrderByStartDateDesc(resume.getId()).stream()
                        .map(ExperienceResponse::from)
                        .toList();
        return ResumeResponse.from(resume, experiences);
    }
}
