package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.company.CompanyRequest;
import com.emyazici.jobportal.dto.company.CompanyResponse;
import com.emyazici.jobportal.entity.Company;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ResourceNotFoundException;
import com.emyazici.jobportal.repository.CompanyRepository;
import com.emyazici.jobportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.emyazici.jobportal.service.TextUtils.clean;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyService(CompanyRepository companyRepository, UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CompanyResponse getMyCompany(Long userId) {
        return companyRepository.findByUserId(userId)
                .map(CompanyResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Şirket profili henüz oluşturulmadı"));
    }

    // Kullanıcı başına tek şirket: yoksa oluşturulur, varsa güncellenir
    @Transactional
    public CompanyResponse saveMyCompany(Long userId, CompanyRequest request) {
        Company company = companyRepository.findByUserId(userId).orElseGet(() -> {
            Company created = new Company();
            // Kullanıcı DB'den çekilmez; foreign key için yalnız id'li bir referans yeter
            created.setUser(userRepository.getReferenceById(userId));
            return created;
        });

        company.setName(request.name().trim());
        company.setDescription(clean(request.description()));
        company.setWebsite(clean(request.website()));
        company.setLocation(clean(request.location()));
        return CompanyResponse.from(companyRepository.save(company));
    }

    // İlan işlemleri şirket profili olmadan yapılamaz
    @Transactional(readOnly = true)
    public Company getCompanyOfUser(Long userId) {
        return companyRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Önce şirket profilinizi oluşturun"));
    }
}
