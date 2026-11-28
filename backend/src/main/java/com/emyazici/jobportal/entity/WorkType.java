package com.emyazici.jobportal.entity;

// DB'de ad (ONSITE...) saklanır; etiket yalnız Thymeleaf sayfalarında gösterilir
public enum WorkType {
    ONSITE("İş yerinde"),
    REMOTE("Uzaktan"),
    HYBRID("Hibrit");

    private final String label;

    WorkType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
