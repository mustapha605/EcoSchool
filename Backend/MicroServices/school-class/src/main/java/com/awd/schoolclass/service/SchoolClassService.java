package com.awd.schoolclass.service;

import com.awd.schoolclass.dto.ClassRequest;
import com.awd.schoolclass.dto.ClassResponse;
import com.awd.schoolclass.dto.PupilRequest;
import com.awd.schoolclass.dto.PupilResponse;
import com.awd.schoolclass.entity.Pupil;
import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.exception.ConflictException;
import com.awd.schoolclass.exception.ResourceNotFoundException;
import com.awd.schoolclass.repository.PupilRepository;
import com.awd.schoolclass.repository.SchoolClassRepository;
import com.awd.schoolclass.repository.SchoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final SchoolRepository schoolRepository;
    private final PupilRepository pupilRepository;

    public SchoolClassService(SchoolClassRepository schoolClassRepository,
                              SchoolRepository schoolRepository,
                              PupilRepository pupilRepository) {
        this.schoolClassRepository = schoolClassRepository;
        this.schoolRepository = schoolRepository;
        this.pupilRepository = pupilRepository;
    }

    @Transactional(readOnly = true)
    public List<ClassResponse> getClasses(Long schoolId) {
        List<SchoolClass> classes = schoolId == null
                ? schoolClassRepository.findAll()
                : schoolClassRepository.findBySchoolId(schoolId);
        return classes.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ClassResponse createClass(ClassRequest request) {
        School school = schoolRepository.findById(request.schoolId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "School " + request.schoolId() + " was not found"));
        SchoolClass schoolClass = new SchoolClass(request.name().trim(), request.gradeLevel().trim(),
                request.academicYear().trim(), school);
        return toResponse(schoolClassRepository.save(schoolClass));
    }

    @Transactional(readOnly = true)
    public ClassResponse getClassById(Long id) {
        return schoolClassRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Class " + id + " was not found"));
    }

    @Transactional
    public PupilResponse enrollPupil(Long classId, PupilRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class " + classId + " was not found"));
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (pupilRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A pupil with this email already exists");
        }

        Pupil pupil = new Pupil(request.firstName().trim(), request.lastName().trim(), email, schoolClass);
        return toResponse(pupilRepository.save(pupil));
    }

    @Transactional(readOnly = true)
    public PupilResponse getPupil(Long id) {
        return pupilRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Pupil " + id + " was not found"));
    }

    private ClassResponse toResponse(SchoolClass schoolClass) {
        return new ClassResponse(schoolClass.getId(), schoolClass.getName(), schoolClass.getGradeLevel(),
                schoolClass.getAcademicYear(), schoolClass.getSchool().getId(), schoolClass.getPupils().size());
    }

    private PupilResponse toResponse(Pupil pupil) {
        return new PupilResponse(pupil.getId(), pupil.getFirstName(), pupil.getLastName(), pupil.getEmail(),
                pupil.getSchoolClass().getId(), pupil.isActive());
    }
}
