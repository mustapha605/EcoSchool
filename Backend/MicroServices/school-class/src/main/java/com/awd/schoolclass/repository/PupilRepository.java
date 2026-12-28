package com.awd.schoolclass.repository;

import com.awd.schoolclass.entity.Pupil;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PupilRepository extends JpaRepository<Pupil, Long> {
}
