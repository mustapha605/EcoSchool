package com.awd.user.repository;

import com.awd.user.entity.UserProfile;
import com.awd.user.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByKeycloakId(String keycloakId);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    @Query("select u from UserProfile u where (:role is null or u.role = :role) and (:schoolId is null or u.schoolId = :schoolId) and (:classId is null or u.classId = :classId)")
    Page<UserProfile> search(@Param("role") UserRole role, @Param("schoolId") Long schoolId, @Param("classId") Long classId, Pageable pageable);
    long countByRole(UserRole role);
}
