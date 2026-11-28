package com.emyazici.jobportal.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Her sayfanın modeline "links" eklenir (navbar'daki giriş/kayıt bağlantıları için).
// Spring'in hata sayfası controller'ını da kapsar; böylece 404/500 sayfalarında da navbar çalışır.
// Thymeleaf 3.1 th:href içinde ${@bean} erişimine izin vermediği için nesne modele konur.
@ControllerAdvice
public class FrontendLinksAdvice {

    private final FrontendLinks frontendLinks;

    public FrontendLinksAdvice(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendLinks = new FrontendLinks(frontendUrl);
    }

    @ModelAttribute("links")
    public FrontendLinks links() {
        return frontendLinks;
    }
}
