package com.awd.scoring.service;

import com.awd.scoring.dto.BadgePatchRequest;
import com.awd.scoring.dto.BadgeRequest;
import com.awd.scoring.dto.BadgeResponse;
import com.awd.scoring.entity.Badge;
import com.awd.scoring.exception.BadRequestException;
import com.awd.scoring.exception.ConflictException;
import com.awd.scoring.exception.ResourceNotFoundException;
import com.awd.scoring.mapper.ScoringMapper;
import com.awd.scoring.repository.BadgeRepository;
import com.awd.scoring.repository.PupilBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final PupilBadgeRepository pupilBadgeRepository;

    public BadgeService(BadgeRepository badgeRepository, PupilBadgeRepository pupilBadgeRepository) {
        this.badgeRepository = badgeRepository;
        this.pupilBadgeRepository = pupilBadgeRepository;
    }

    @Transactional(readOnly = true)
    public List<BadgeResponse> findAll() {
        return badgeRepository.findAllByOrderByRequiredPointsAscIdAsc().stream()
                .map(ScoringMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BadgeResponse findById(Long id) {
        return ScoringMapper.toResponse(getBadge(id));
    }

    /** Code and name are unique -> 409. */
    public BadgeResponse create(BadgeRequest request) {
        checkCode(request.code().trim(), null);
        checkName(request.name().trim(), null);
        return ScoringMapper.toResponse(badgeRepository.save(ScoringMapper.toEntity(request)));
    }

    public BadgeResponse update(Long id, BadgeRequest request) {
        Badge badge = getBadge(id);
        checkCode(request.code().trim(), id);
        checkName(request.name().trim(), id);
        ScoringMapper.updateEntity(badge, request);
        return ScoringMapper.toResponse(badge);
    }

    /** Changes only the fields that are sent. */
    public BadgeResponse patch(Long id, BadgePatchRequest request) {
        if (request.code() == null && request.name() == null
                && request.description() == null && request.requiredPoints() == null) {
            throw new BadRequestException("At least one field must be provided");
        }
        Badge badge = getBadge(id);
        if (request.code() != null) {
            checkCode(request.code().trim(), id);
            badge.setCode(request.code().trim());
        }
        if (request.name() != null) {
            checkName(request.name().trim(), id);
            badge.setName(request.name().trim());
        }
        if (request.description() != null) {
            badge.setDescription(request.description());
        }
        if (request.requiredPoints() != null) {
            badge.setRequiredPoints(request.requiredPoints());
        }
        return ScoringMapper.toResponse(badge);
    }

    /** A badge that has been awarded cannot be deleted (matches the foreign key in the SQL script). */
    public void delete(Long id) {
        Badge badge = getBadge(id);
        long awards = pupilBadgeRepository.countByBadgeId(id);
        if (awards > 0) {
            throw new ConflictException("Badge " + id + " has been awarded " + awards + " time(s) and cannot be deleted");
        }
        badgeRepository.delete(badge);
    }

    Badge getBadge(Long id) {
        return badgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Badge", id));
    }

    private void checkCode(String code, Long id) {
        boolean used = id == null
                ? badgeRepository.existsByCodeIgnoreCase(code)
                : badgeRepository.existsByCodeIgnoreCaseAndIdNot(code, id);
        if (used) {
            throw new ConflictException("A badge with code '" + code + "' already exists");
        }
    }

    private void checkName(String name, Long id) {
        boolean used = id == null
                ? badgeRepository.existsByNameIgnoreCase(name)
                : badgeRepository.existsByNameIgnoreCaseAndIdNot(name, id);
        if (used) {
            throw new ConflictException("A badge named '" + name + "' already exists");
        }
    }
}
