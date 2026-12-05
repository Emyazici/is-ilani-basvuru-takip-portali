package com.emyazici.jobportal.dto.admin;

// Yönetici panelinin üstündeki özet sayılar
public record AdminStatsResponse(
        long candidates,
        long employers,
        long admins,
        long openJobs,
        long closedJobs,
        long applications) {
}
