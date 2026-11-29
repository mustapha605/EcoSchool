package tn.esprit.ecoschool.scoring.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.ecoschool.scoring.entity.ScoreEntry;
import tn.esprit.ecoschool.scoring.entity.SourceType;

public interface ScoreEntryRepository
        extends JpaRepository<ScoreEntry, Long>, JpaSpecificationExecutor<ScoreEntry> {

    boolean existsBySourceTypeAndSourceId(SourceType sourceType, String sourceId);

    /** Null when the pupil has no entry. */
    @Query("select sum(s.points) from ScoreEntry s where s.pupilId = :pupilId")
    Long sumPointsByPupilId(@Param("pupilId") String pupilId);

    /** Null when the class has no entry. */
    @Query("select sum(s.points) from ScoreEntry s where s.classId = :classId")
    Long sumPointsByClassId(@Param("classId") String classId);

    @Query("""
            select s.pupilId as pupilId, s.classId as classId, sum(s.points) as totalPoints
            from ScoreEntry s
            group by s.pupilId, s.classId
            order by sum(s.points) desc, s.pupilId asc
            """)
    List<PupilTotal> findLeaderboard(Pageable pageable);

    @Query("""
            select s.pupilId as pupilId, s.classId as classId, sum(s.points) as totalPoints
            from ScoreEntry s
            where s.classId = :classId
            group by s.pupilId, s.classId
            order by sum(s.points) desc, s.pupilId asc
            """)
    List<PupilTotal> findLeaderboardByClassId(@Param("classId") String classId, Pageable pageable);

    /** Classes ranked by their total points. */
    @Query("""
            select s.classId as classId, sum(s.points) as totalPoints
            from ScoreEntry s
            group by s.classId
            order by sum(s.points) desc, s.classId asc
            """)
    List<ClassTotal> findClassLeaderboard(Pageable pageable);
}
