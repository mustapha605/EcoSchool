package com.awd.schoolclass.config;

import com.awd.schoolclass.entity.School;
import com.awd.schoolclass.entity.SchoolClass;
import com.awd.schoolclass.repository.SchoolClassRepository;
import com.awd.schoolclass.repository.SchoolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DemoDataConfiguration {

    @Bean
    CommandLineRunner seedDemoSchoolAndClasses(SchoolRepository schoolRepository,
                                                SchoolClassRepository classRepository) {
        return args -> {
            if (schoolRepository.count() > 0 || classRepository.count() > 0) {
                return;
            }

            School school = new School(
                    "Eco Demo School", "Rabat", "10000", "demo.principal@example.test");
            school.setCountry("Morocco");
            school = schoolRepository.save(school);

            classRepository.saveAll(List.of(
                    new SchoolClass("Demo 6A", "6", "2026-2027", school),
                    new SchoolClass("Demo 6B", "6", "2026-2027", school)));
        };
    }
}
