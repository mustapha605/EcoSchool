package com.awd.schoolclass.repository;

import com.awd.schoolclass.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {
    boolean existsByPrincipalEmailIgnoreCase(String principalEmail);
    boolean existsByNameIgnoreCase(String name);
}
