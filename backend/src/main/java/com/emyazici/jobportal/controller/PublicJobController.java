package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.entity.WorkType;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.service.JobService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.Arrays;

// Girişsiz görüntülenen ilan sayfaları (SecurityConfig'te permitAll)
@Controller
@RequestMapping("/jobs")
public class PublicJobController {

    private static final int MAX_KEYWORD_LENGTH = 100;

    private final JobService jobService;

    public PublicJobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String workType,
                       Model model) {
        String keyword = q == null ? null : q.strip();
        if (keyword != null && keyword.length() > MAX_KEYWORD_LENGTH) {
            keyword = keyword.substring(0, MAX_KEYWORD_LENGTH);
        }
        WorkType selectedType = parseWorkType(workType);

        model.addAttribute("jobs", jobService.searchOpenJobs(keyword, selectedType));
        model.addAttribute("q", keyword);
        model.addAttribute("selectedType", selectedType);
        model.addAttribute("workTypes", WorkType.values());
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("job", jobService.getOpenJob(id));
        return "jobs/detail";
    }

    // Olmayan veya kapalı ilan: JSON değil, 404 sayfası. sendError isteği Spring Boot'un
    // standart hata akışına (/error → templates/error/404.html) yönlendirir; diğer hata sayfalarıyla aynı yol.
    @ExceptionHandler(ResourceNotFoundException.class)
    public void notFound(HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.NOT_FOUND.value());
    }

    // Bilinmeyen değer hata vermez, filtre uygulanmaz
    private WorkType parseWorkType(String value) {
        return Arrays.stream(WorkType.values())
                .filter(type -> type.name().equals(value))
                .findFirst()
                .orElse(null);
    }
}
