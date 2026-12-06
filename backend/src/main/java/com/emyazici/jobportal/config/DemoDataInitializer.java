package com.emyazici.jobportal.config;

import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;
import com.emyazici.jobportal.entity.ApplicationStatusHistory;
import com.emyazici.jobportal.entity.Company;
import com.emyazici.jobportal.entity.ExperienceType;
import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.entity.Resume;
import com.emyazici.jobportal.entity.ResumeExperience;
import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.entity.WorkType;
import com.emyazici.jobportal.repository.ApplicationRepository;
import com.emyazici.jobportal.repository.ApplicationStatusHistoryRepository;
import com.emyazici.jobportal.repository.CompanyRepository;
import com.emyazici.jobportal.repository.JobRepository;
import com.emyazici.jobportal.repository.ResumeExperienceRepository;
import com.emyazici.jobportal.repository.ResumeRepository;
import com.emyazici.jobportal.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

// Demo ve sunum için örnek veri. Yalnız app.demo.enabled=true iken (canlıda DEMO_DATA) çalışır.
// İlk demo hesabı zaten varsa hiçbir şey yapmaz: yeniden başlatmada veri ikinci kez eklenmez.
// Hepsi tek transaction: yarıda hata olursa yarım veri kalmaz.
@Component
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String MARKER_EMAIL = "isveren1@example.com";

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeExperienceRepository experienceRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String password;

    public DemoDataInitializer(UserRepository userRepository, CompanyRepository companyRepository,
                               JobRepository jobRepository, ResumeRepository resumeRepository,
                               ResumeExperienceRepository experienceRepository,
                               ApplicationRepository applicationRepository,
                               ApplicationStatusHistoryRepository historyRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${app.demo.enabled}") boolean enabled,
                               @Value("${app.demo.password}") String password) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.experienceRepository = experienceRepository;
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || userRepository.existsByEmail(MARKER_EMAIL)) {
            return;
        }
        if (password.length() < 8) {
            log.warn("app.demo.password en az 8 karakter olmalı; demo verisi eklenmedi");
            return;
        }
        // Şifre bir kez hash'lenir, tüm demo hesapları aynı şifreyi kullanır (BCrypt yavaştır)
        String passwordHash = passwordEncoder.encode(password);

        // İşverenler ve şirketler
        User employer1 = user("isveren1@example.com", "Selin Arslan", Role.EMPLOYER, passwordHash);
        Company kuzey = company(employer1, "Kuzey Bulut Teknoloji", "İstanbul",
                "Bulut tabanlı kurumsal yazılımlar geliştiren, 60 kişilik bir ekibiz.");
        User employer2 = user("isveren2@example.com", "Burak Demir", Role.EMPLOYER, passwordHash);
        Company ege = company(employer2, "Ege Veri Analitik", "İzmir",
                "Perakende ve lojistik firmalarına veri analizi ve raporlama hizmeti veriyoruz.");

        // İlanlar (biri kapalı: herkese açık listede görünmez)
        Job javaJob = job(kuzey, "Junior Java Backend Geliştirici", "İstanbul", WorkType.HYBRID,
                "35.000 - 45.000 TL", JobStatus.OPEN,
                "Spring Boot ile REST servisleri geliştirecek, kod incelemelerine katılacak bir ekip arkadaşı arıyoruz. "
                        + "Java, SQL ve Git bilgisi beklenir.");
        Job reactJob = job(kuzey, "React Frontend Geliştirici", "Türkiye", WorkType.REMOTE,
                "40.000 - 55.000 TL", JobStatus.OPEN,
                "Müşteri panelimizin arayüzünü React ile geliştirecek, tasarım ekibiyle birlikte çalışacak geliştirici arıyoruz.");
        Job devopsJob = job(kuzey, "DevOps Stajyeri", "İstanbul", WorkType.ONSITE,
                null, JobStatus.CLOSED,
                "Linux, Docker ve CI/CD süreçlerini öğrenmek isteyen öğrenciler için 3 aylık staj.");
        Job analystJob = job(ege, "Veri Analisti", "İzmir", WorkType.HYBRID,
                "38.000 - 50.000 TL", JobStatus.OPEN,
                "SQL ve Python ile satış verilerini analiz edip yönetim için raporlar hazırlayacak analist arıyoruz.");
        Job pythonJob = job(ege, "Python Geliştirici", "Türkiye", WorkType.REMOTE,
                null, JobStatus.OPEN,
                "Veri toplama ve raporlama servislerimizi geliştirecek, Python ve REST API deneyimi olan geliştirici.");
        job(ege, "İş Analisti", "İzmir", WorkType.ONSITE,
                "30.000 - 40.000 TL", JobStatus.OPEN,
                "Müşteri ihtiyaçlarını dinleyip yazılım ekibi için gereksinim dokümanı hazırlayacak iş analisti.");

        // Adaylar, özgeçmişler, deneyim ve eğitim
        User ayse = user("aday1@example.com", "Ayşe Yılmaz", Role.CANDIDATE, passwordHash);
        Resume ayseResume = resume(ayse, "Junior Backend Geliştirici", "0555 000 00 01",
                "Java, Spring Boot, MySQL, Git",
                "Bilgisayar mühendisliği son sınıf öğrencisiyim; Spring Boot ile REST servisleri geliştiriyorum.");
        experience(ayseResume, ExperienceType.EXPERIENCE, "Yazılım Stajyeri", "Delta Yazılım",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 8, 31),
                "Spring Boot ile iç raporlama servisine yeni uçlar ekledim.");
        experience(ayseResume, ExperienceType.EDUCATION, "Bilgisayar Mühendisliği", "Marmara Teknik Üniversitesi",
                LocalDate.of(2023, 9, 15), null, null);

        User mehmet = user("aday2@example.com", "Mehmet Kaya", Role.CANDIDATE, passwordHash);
        Resume mehmetResume = resume(mehmet, "Frontend Geliştirici", "0555 000 00 02",
                "JavaScript, React, HTML, CSS, Bootstrap",
                "2 yıldır React ile kullanıcı arayüzleri geliştiriyorum.");
        experience(mehmetResume, ExperienceType.EXPERIENCE, "Frontend Geliştirici", "Pusula Dijital Ajans",
                LocalDate.of(2024, 10, 1), null,
                "Kurumsal müşteriler için React ile web siteleri ve yönetim panelleri geliştiriyorum.");
        experience(mehmetResume, ExperienceType.EDUCATION, "Bilgisayar Programcılığı", "Kent Meslek Yüksekokulu",
                LocalDate.of(2022, 9, 15), LocalDate.of(2024, 6, 30), null);

        User zeynep = user("aday3@example.com", "Zeynep Çelik", Role.CANDIDATE, passwordHash);
        Resume zeynepResume = resume(zeynep, "Veri Analisti", "0555 000 00 03",
                "SQL, Python, Pandas, Power BI",
                "İstatistik mezunuyum; veri temizleme, analiz ve görselleştirme üzerine çalışıyorum.");
        experience(zeynepResume, ExperienceType.EXPERIENCE, "Veri Analizi Stajyeri", "Liman Lojistik",
                LocalDate.of(2025, 6, 1), LocalDate.of(2025, 9, 30),
                "Teslimat verilerinden haftalık performans raporları hazırladım.");
        experience(zeynepResume, ExperienceType.EDUCATION, "İstatistik", "Ege Kıyı Üniversitesi",
                LocalDate.of(2021, 9, 15), LocalDate.of(2025, 6, 30), null);

        // Başvurular: farklı aşamalarda, aşama geçmişiyle (ilk kayıt aday, sonrakiler işveren)
        apply(ayse, javaJob, employer1, ApplicationStatus.REVIEWING, ApplicationStatus.INTERVIEW);
        apply(ayse, devopsJob, employer1, ApplicationStatus.REVIEWING, ApplicationStatus.REJECTED);
        apply(mehmet, reactJob, employer1, ApplicationStatus.REVIEWING);
        apply(mehmet, javaJob, employer1);
        apply(zeynep, analystJob, employer2,
                ApplicationStatus.REVIEWING, ApplicationStatus.INTERVIEW, ApplicationStatus.OFFER);
        apply(zeynep, pythonJob, employer2, ApplicationStatus.REJECTED);

        log.info("Demo verisi eklendi: 2 işveren, 6 ilan, 3 aday, 6 başvuru");
    }

    private User user(String email, String fullName, Role role, String passwordHash) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setPasswordHash(passwordHash);
        return userRepository.save(user);
    }

    private Company company(User owner, String name, String location, String description) {
        Company company = new Company();
        company.setUser(owner);
        company.setName(name);
        company.setLocation(location);
        company.setDescription(description);
        return companyRepository.save(company);
    }

    private Job job(Company company, String title, String location, WorkType workType,
                    String salaryRange, JobStatus status, String description) {
        Job job = new Job();
        job.setCompany(company);
        job.setTitle(title);
        job.setLocation(location);
        job.setWorkType(workType);
        job.setSalaryRange(salaryRange);
        job.setStatus(status);
        job.setDescription(description);
        return jobRepository.save(job);
    }

    private Resume resume(User owner, String title, String phone, String skills, String summary) {
        Resume resume = new Resume();
        resume.setUser(owner);
        resume.setTitle(title);
        resume.setPhone(phone);
        resume.setSkills(skills);
        resume.setSummary(summary);
        return resumeRepository.save(resume);
    }

    private void experience(Resume resume, ExperienceType type, String title, String organization,
                            LocalDate startDate, LocalDate endDate, String description) {
        ResumeExperience experience = new ResumeExperience();
        experience.setResume(resume);
        experience.setType(type);
        experience.setTitle(title);
        experience.setOrganization(organization);
        experience.setStartDate(startDate);
        experience.setEndDate(endDate);
        experience.setDescription(description);
        experienceRepository.save(experience);
    }

    // Başvuru APPLIED ile başlar; verilen aşamalar sırayla işverenin değişikliği olarak geçmişe yazılır
    private void apply(User candidate, Job job, User employer, ApplicationStatus... steps) {
        Application application = new Application();
        application.setUser(candidate);
        application.setJob(job);
        application.setCoverLetter("Merhaba, ilanınızla ilgileniyorum. Özgeçmişimi incelemenizi rica ederim.");
        application.setStatus(ApplicationStatus.APPLIED);
        applicationRepository.save(application);
        history(application, null, ApplicationStatus.APPLIED, candidate);

        ApplicationStatus current = ApplicationStatus.APPLIED;
        for (ApplicationStatus next : steps) {
            if (!current.canMoveTo(next)) {
                throw new IllegalStateException("Geçersiz demo aşaması: " + current + " -> " + next);
            }
            history(application, current, next, employer);
            current = next;
        }
        application.setStatus(current);
    }

    private void history(Application application, ApplicationStatus oldStatus,
                         ApplicationStatus newStatus, User changedBy) {
        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setApplication(application);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        historyRepository.save(history);
    }
}
