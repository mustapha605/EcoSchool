package com.awd.schoolclass.service;

import com.awd.schoolclass.dto.SchoolRequest;
import com.awd.schoolclass.dto.SchoolResponse;
import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.exception.ConflictException;
import com.awd.schoolclass.exception.ResourceNotFoundException;
import com.awd.schoolclass.repository.SchoolRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;

    public SchoolService(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
    }

    @Transactional(readOnly = true)
    public Page<SchoolResponse> getSchools(Pageable pageable) {
        return schoolRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public SchoolResponse createSchool(SchoolRequest request) {
        String name = request.name().trim();
        if (schoolRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("A school with this name already exists");
        }
        String principalEmail = normalizeEmail(request.principalEmail());
        if (principalEmail != null && schoolRepository.existsByPrincipalEmailIgnoreCase(principalEmail)) {
            throw new ConflictException("A school with this principal email already exists");
        }

        School school = new School(name, clean(request.city()),
                clean(request.postalCode()), principalEmail);
        school.setCountry(clean(request.country()));
        return toResponse(schoolRepository.save(school));
    }

    @Transactional(readOnly = true)
    public SchoolResponse getSchool(Long id) {
        return schoolRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("School " + id + " was not found"));
    }

    private SchoolResponse toResponse(School school) {
        return new SchoolResponse(school.getId(), school.getName(), school.getCity(),
                school.getPostalCode(), school.getCountry(), school.getPrincipalEmail(),
                school.getRegisteredAt(), school.getClasses().size());
    }

    private static String normalizeEmail(String email) {
        String cleaned = clean(email);
        return cleaned == null ? null : cleaned.toLowerCase(Locale.ROOT);
    }

    private static String clean(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}
