package tn.esprit.ecoschool.scoring.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.ecoschool.scoring.common.exception.BadRequestException;
import tn.esprit.ecoschool.scoring.common.exception.ConflictException;
import tn.esprit.ecoschool.scoring.common.exception.ResourceNotFoundException;
import tn.esprit.ecoschool.scoring.dto.ClassLeaderboardEntryResponse;
import tn.esprit.ecoschool.scoring.dto.ClassScoreResponse;
import tn.esprit.ecoschool.scoring.dto.LeaderboardEntryResponse;
import tn.esprit.ecoschool.scoring.dto.PupilScoreResponse;
import tn.esprit.ecoschool.scoring.dto.ScoreEntryRequest;
import tn.esprit.ecoschool.scoring.entity.ScoreEntry;
import tn.esprit.ecoschool.scoring.entity.SourceType;
import tn.esprit.ecoschool.scoring.mapper.ScoreEntryMapper;
import tn.esprit.ecoschool.scoring.repository.ClassTotal;
import tn.esprit.ecoschool.scoring.repository.PupilTotal;
import tn.esprit.ecoschool.scoring.repository.ScoreEntryRepository;

/** Business logic for score entries, scores and leaderboards. */
@Service
@Transactional
public class ScoreEntryService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_LEADERBOARD_LIMIT = 10;

    private final ScoreEntryRepository repository;
    private final ScoreEntryMapper mapper;
    private final PupilBadgeService pupilBadgeService;

    public ScoreEntryService(ScoreEntryRepository repository, ScoreEntryMapper mapper,
                             PupilBadgeService pupilBadgeService) {
        this.repository = repository;
        this.mapper = mapper;
        this.pupilBadgeService = pupilBadgeService;
    }

    @Transactional(readOnly = true)
    public Page<ScoreEntry> findAll(String pupilId, String classId, SourceType sourceType, int page, int size) {
        if (page < 1) {
            throw new BadRequestException("page must be at least 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }

        Specification<ScoreEntry> filter = (root, query, cb) -> cb.conjunction();
        if (pupilId != null && !pupilId.isBlank()) {
            filter = filter.and((root, query, cb) -> cb.equal(root.get("pupilId"), pupilId));
        }
        if (classId != null && !classId.isBlank()) {
            filter = filter.and((root, query, cb) -> cb.equal(root.get("classId"), classId));
        }
        if (sourceType != null) {
            filter = filter.and((root, query, cb) -> cb.equal(root.get("sourceType"), sourceType));
        }

        Pageable pageable = PageRequest.of(page - 1, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        return repository.findAll(filter, pageable);
    }

    @Transactional(readOnly = true)
    public ScoreEntry findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Score entry " + id + " not found"));
    }

    /**
     * Rule: the same source event (sourceType + sourceId) is counted only once -> 409.
     * Then the badges reached by the pupil's new total are awarded automatically.
     */
    public ScoreEntry create(ScoreEntryRequest request) {
        String sourceId = request.sourceId().trim();
        if (repository.existsBySourceTypeAndSourceId(request.sourceType(), sourceId)) {
            throw new ConflictException("Points for " + request.sourceType() + " " + sourceId
                    + " have already been recorded");
        }
        ScoreEntry saved = repository.save(mapper.toEntity(request));
        Long total = repository.sumPointsByPupilId(saved.getPupilId());
        pupilBadgeService.awardReachedBadges(saved.getPupilId(), total == null ? 0 : total);
        return saved;
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Score entry " + id + " not found");
        }
        repository.deleteById(id);
    }

    /** MS4 does not know the pupils (they belong to MS1): an unknown pupil simply has 0 points. */
    @Transactional(readOnly = true)
    public PupilScoreResponse getPupilScore(String pupilId) {
        Long total = repository.sumPointsByPupilId(pupilId);
        return new PupilScoreResponse(pupilId, total == null ? 0 : total);
    }

    @Transactional(readOnly = true)
    public ClassScoreResponse getClassScore(String classId) {
        Long total = repository.sumPointsByClassId(classId);
        return new ClassScoreResponse(classId, total == null ? 0 : total);
    }

    /** Use case "Consulter le classement des classes": classes ranked by total points. */
    @Transactional(readOnly = true)
    public List<ClassLeaderboardEntryResponse> getClassLeaderboard(Integer limit) {
        List<ClassTotal> rows = repository.findClassLeaderboard(PageRequest.of(0, checkLimit(limit)));
        List<ClassLeaderboardEntryResponse> leaderboard = new ArrayList<>();
        int rank = 1;
        for (ClassTotal row : rows) {
            leaderboard.add(new ClassLeaderboardEntryResponse(rank++, row.getClassId(), row.getTotalPoints()));
        }
        return leaderboard;
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard(String classId, Integer limit) {
        Pageable pageable = PageRequest.of(0, checkLimit(limit));
        List<PupilTotal> rows = (classId == null || classId.isBlank())
                ? repository.findLeaderboard(pageable)
                : repository.findLeaderboardByClassId(classId, pageable);

        List<LeaderboardEntryResponse> leaderboard = new ArrayList<>();
        int rank = 1;
        for (PupilTotal row : rows) {
            leaderboard.add(new LeaderboardEntryResponse(rank++, row.getPupilId(), row.getClassId(),
                    row.getTotalPoints()));
        }
        return leaderboard;
    }

    private int checkLimit(Integer limit) {
        int max = limit == null ? DEFAULT_LEADERBOARD_LIMIT : limit;
        if (max < 1 || max > MAX_PAGE_SIZE) {
            throw new BadRequestException("limit must be between 1 and " + MAX_PAGE_SIZE);
        }
        return max;
    }
}
