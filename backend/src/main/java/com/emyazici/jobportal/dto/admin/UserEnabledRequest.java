package com.emyazici.jobportal.dto.admin;

import jakarta.validation.constraints.NotNull;

// Boolean (kutulu): alan gönderilmezse null olur ve @NotNull yakalar
public record UserEnabledRequest(@NotNull Boolean enabled) {
}
