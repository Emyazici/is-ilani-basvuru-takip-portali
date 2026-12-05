package com.emyazici.jobportal.controller;

// Thymeleaf sayfalarından React'e giden bağlantılar; şablonlarda ${links.login()} gibi kullanılır.
// Canlıda React aynı sunucudan sunulursa app.frontend-url boş bırakılır (aynı origin).
public class FrontendLinks {

    private final String baseUrl;

    public FrontendLinks(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String login() {
        return baseUrl + "/login";
    }

    public String register() {
        return baseUrl + "/register";
    }

    public String remoteJobs() {
        return baseUrl + "/remote-jobs";
    }

    public String apply(Long jobId) {
        return baseUrl + "/jobs/" + jobId + "/apply";
    }
}
