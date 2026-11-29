package com.awd.schoolclass.repository;

import com.awd.schoolclass.entity.Pupil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PupilRepository extends JpaRepository<Pupil, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
