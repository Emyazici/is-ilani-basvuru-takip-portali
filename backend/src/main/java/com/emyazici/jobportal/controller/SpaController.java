package com.emyazici.jobportal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// React yollarında doğrudan açılış veya yenileme Spring'e gelir; Spring bu yolları tanımaz.
// İstek React'in index.html'ine iletilir (forward: adres çubuğu değişmez), sayfayı React Router seçer.
// Yollar tek tek yazılır: /** yakalayıcısı Thymeleaf (/, /jobs, /jobs/{id}) ve /api ile çakışır.
// SecurityConfig'teki SPA_ROUTES listesiyle aynı tutulmalı.
@Controller
public class SpaController {

    @GetMapping({
            "/login", "/register", "/remote-jobs",
            "/candidate", "/candidate/**",
            "/employer", "/employer/**",
            "/admin",
            "/jobs/{id}/apply"})
    public String forwardToReact() {
        return "forward:/index.html";
    }
}
