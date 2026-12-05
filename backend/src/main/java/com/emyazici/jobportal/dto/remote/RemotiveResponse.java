package com.emyazici.jobportal.dto.remote;

import java.util.List;

// Remotive'in döndüğü JSON; yalnız kullanılan alanlar, diğerleri (legal-notice vb.) yok sayılır
public record RemotiveResponse(List<RemotiveJob> jobs) {
}
