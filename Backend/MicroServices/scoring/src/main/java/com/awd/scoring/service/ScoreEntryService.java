package com.awd.scoring.service;

import com.awd.scoring.dto.ClassLeaderboardEntryResponse;
import com.awd.scoring.dto.ClassScoreResponse;
import com.awd.scoring.dto.LeaderboardEntryResponse;
import com.awd.scoring.dto.PageResponse;
import com.awd.scoring.dto.PupilScoreResponse;
import com.awd.scoring.dto.ScoreEntryRequest;
import com.awd.scoring.dto.ScoreEntryResponse;
import com.awd.scoring.entity.ScoreEntry;
import com.awd.scoring.entity.SourceType;
import com.awd.scoring.exception.BadRequestException;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.exception.ResourceNotFoundException;
import com.awd.scoring.mapper.ScoringMapper;
import com.awd.scoring.repository.ClassTotal;
import com.awd.scoring.repository.PupilTotal;
import com.awd.scoring.repository.ScoreEntryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ScoreEntryService {

    private static final int MAX_SIZE = 100;
    private static final int DEFAULT_LIMIT = 10;

    private final ScoreEntryRepository scoreEntryRepository;
    private final PupilBadgeService pupilBadgeService;

    public ScoreEntryService(ScoreEntryRepository scoreEntryRepository, PupilBadgeService pupilBadgeService) {
        this.scoreEntryRepository = scoreEntryRepository;
        this.pupilBadgeService = pupilBadgeService;
    }

    /** Lists score entries, optionally filtered by pupil, class and/or source type. */
    @Transactional(readOnly = true)
    public PageResponse<ScoreEntryResponse> search(String pupilId, String classId, SourceType sourceType,
                                                   int page, int size) {
        if (page < 1) {
            throw new BadRequestException("page must be at least 1");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_SIZE);
        }
        return ScoringMapper.toPage(scoreEntryRepository.search(blankToNull(pupilId), blankToNull(classId),
                sourceType, PageRequest.of(page - 1, size)));
    }

    @Transactional(readOnly = true)
    public ScoreEntryResponse findById(Long id) {
        return ScoringMapper.toResponse(getScoreEntry(id));
    }

    /**
     * The same event (sourceType + sourceId) is counted only once -> 409.
     * Then the badges reached by the pupil's new total are awarded automatically.
     */
    public ScoreEntryResponse create(ScoreEntryRequest request) {
        String sourceId = request.sourceId().trim();
        if (scoreEntryRepository.existsBySourceTypeAndSourceId(request.sourceType(), sourceId)) {
            throw new ConflictException("Points for " + request.sourceType() + " " + sourceId
                    + " have already been recorded");
        }
        ScoreEntry saved = scoreEntryRepository.save(ScoringMapper.toEntity(request));
        pupilBadgeService.awardReachedBadges(saved.getPupilId(), total(scoreEntryRepository.sumPointsByPupilId(saved.getPupilId())));
        return ScoringMapper.toResponse(saved);
    }

    /** Badges already earned are kept. */
    public void delete(Long id) {
        scoreEntryRepository.delete(getScoreEntry(id));
    }

    /** An unknown pupil simply has 0 points (pupils belong to MS1). */
    @Transactional(readOnly = true)
    public PupilScoreResponse getPupilScore(String pupilId) {
        return new PupilScoreResponse(pupilId, total(scoreEntryRepository.sumPointsByPupilId(pupilId)));
    }

    @Transactional(readOnly = true)
    public ClassScoreResponse getClassScore(String classId) {
        return new ClassScoreResponse(classId, total(scoreEntryRepository.sumPointsByClassId(classId)));
    }

    /** Pupils ranked by points; classId null or blank = all classes. */
    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard(String classId, Integer limit) {
        List<PupilTotal> rows = scoreEntryRepository.findLeaderboard(blankToNull(classId),
                PageRequest.of(0, checkLimit(limit)));
        List<LeaderboardEntryResponse> leaderboard = new ArrayList<>();
        int rank = 1;
        for (PupilTotal row : rows) {
            leaderboard.add(new LeaderboardEntryResponse(rank++, row.getPupilId(), row.getClassId(), row.getTotalPoints()));
        }
        return leaderboard;
    }

    /** Classes ranked by points. */
    @Transactional(readOnly = true)
    public List<ClassLeaderboardEntryResponse> getClassLeaderboard(Integer limit) {
        List<ClassTotal> rows = scoreEntryRepository.findClassLeaderboard(PageRequest.of(0, checkLimit(limit)));
        List<ClassLeaderboardEntryResponse> leaderboard = new ArrayList<>();
        int rank = 1;
        for (ClassTotal row : rows) {
            leaderboard.add(new ClassLeaderboardEntryResponse(rank++, row.getClassId(), row.getTotalPoints()));
        }
        return leaderboard;
    }

    private ScoreEntry getScoreEntry(Long id) {
        return scoreEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Score entry", id));
    }

    private int checkLimit(Integer limit) {
        int max = limit == null ? DEFAULT_LIMIT : limit;
        if (max < 1 || max > MAX_SIZE) {
            throw new BadRequestException("limit must be between 1 and " + MAX_SIZE);
        }
        return max;
    }

    private static long total(Long sum) {
        return sum == null ? 0 : sum;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
