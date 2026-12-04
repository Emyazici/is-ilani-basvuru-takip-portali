package com.emyazici.jobportal.entity;

import java.util.Arrays;
import java.util.List;

// Sıra önemli: aşamalar yalnız ileri gider (ordinal karşılaştırması)
public enum ApplicationStatus {
    APPLIED,
    REVIEWING,
    INTERVIEW,
    OFFER,
    REJECTED;

    // Teklif ve ret son durumdur, değişmez
    public boolean isFinal() {
        return this == OFFER || this == REJECTED;
    }

    // İleri gidilir, aşama atlanabilir; ret son olmayan her aşamadan seçilebilir
    public boolean canMoveTo(ApplicationStatus next) {
        if (isFinal() || next == this) {
            return false;
        }
        return next == REJECTED || next.ordinal() > ordinal();
    }

    // İşveren ekranındaki seçenekler de aynı kuraldan çıkar
    public List<ApplicationStatus> nextStatuses() {
        return Arrays.stream(values()).filter(this::canMoveTo).toList();
    }
}
