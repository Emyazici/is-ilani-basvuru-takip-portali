package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.service.JobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// @Controller: JSON değil, Thymeleaf şablonunun adını döner
@Controller
public class HomeController {

    private final JobService jobService;

    public HomeController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("latestJobs", jobService.latestOpenJobs());
        return "index";
    }
}
