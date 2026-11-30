package com.awd.scoring.repository;

import com.awd.scoring.entity.ScoreEntry;
import com.awd.scoring.entity.SourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScoreEntryRepository extends JpaRepository<ScoreEntry, Long> {

    /** Optional filters: a null parameter means "no filter". Newest entries first. */
    @Query(value = """
            select s from ScoreEntry s
            where (:pupilId is null or s.pupilId = :pupilId)
              and (:classId is null or s.classId = :classId)
              and (:sourceType is null or s.sourceType = :sourceType)
            order by s.createdAt desc, s.id desc
            """,
            countQuery = """
            select count(s) from ScoreEntry s
            where (:pupilId is null or s.pupilId = :pupilId)
              and (:classId is null or s.classId = :classId)
              and (:sourceType is null or s.sourceType = :sourceType)
            """)
    Page<ScoreEntry> search(@Param("pupilId") String pupilId, @Param("classId") String classId,
                            @Param("sourceType") SourceType sourceType, Pageable pageable);

    boolean existsBySourceTypeAndSourceId(SourceType sourceType, String sourceId);

    /** Null when the pupil has no entry. */
    @Query("select sum(s.points) from ScoreEntry s where s.pupilId = :pupilId")
    Long sumPointsByPupilId(@Param("pupilId") String pupilId);

    /** Null when the class has no entry. */
    @Query("select sum(s.points) from ScoreEntry s where s.classId = :classId")
    Long sumPointsByClassId(@Param("classId") String classId);

    /** Pupils ranked by points; classId null = all classes. */
    @Query("""
            select s.pupilId as pupilId, s.classId as classId, sum(s.points) as totalPoints
            from ScoreEntry s
            where (:classId is null or s.classId = :classId)
            group by s.pupilId, s.classId
            order by sum(s.points) desc, s.pupilId asc
            """)
    List<PupilTotal> findLeaderboard(@Param("classId") String classId, Pageable pageable);

    /** Classes ranked by points. */
    @Query("""
            select s.classId as classId, sum(s.points) as totalPoints
            from ScoreEntry s
            group by s.classId
            order by sum(s.points) desc, s.classId asc
            """)
    List<ClassTotal> findClassLeaderboard(Pageable pageable);
}
