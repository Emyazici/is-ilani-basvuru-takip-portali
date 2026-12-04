package com.emyazici.jobportal.dto.resume;

import com.emyazici.jobportal.entity.ExperienceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Bitiş tarihinin başlangıçtan önce olmaması iki alana birden bakar; service'te kontrol edilir
public record ExperienceRequest(
        @NotNull(message = "Tür zorunludur")
        ExperienceType type,

        @NotBlank(message = "Başlık zorunludur")
        @Size(max = 150, message = "Başlık en fazla 150 karakter olabilir")
        String title,

        @NotBlank(message = "Kurum zorunludur")
        @Size(max = 150, message = "Kurum en fazla 150 karakter olabilir")
        String organization,

        @NotNull(message = "Başlangıç tarihi zorunludur")
        @PastOrPresent(message = "Başlangıç tarihi ileri bir tarih olamaz")
        LocalDate startDate,

        // Boşsa devam ediyor demektir
        LocalDate endDate,

        @Size(max = 2000, message = "Açıklama en fazla 2000 karakter olabilir")
        String description) {
}
