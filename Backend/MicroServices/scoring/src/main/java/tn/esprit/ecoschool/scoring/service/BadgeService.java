package tn.esprit.ecoschool.scoring.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.ecoschool.scoring.common.exception.BadRequestException;
import tn.esprit.ecoschool.scoring.common.exception.ConflictException;
import tn.esprit.ecoschool.scoring.common.exception.ResourceNotFoundException;
import tn.esprit.ecoschool.scoring.dto.BadgePatchRequest;
import tn.esprit.ecoschool.scoring.dto.BadgeRequest;
import tn.esprit.ecoschool.scoring.entity.Badge;
import tn.esprit.ecoschool.scoring.repository.BadgeRepository;
import tn.esprit.ecoschool.scoring.repository.PupilBadgeRepository;

/** Business logic for badges. */
@Service
@Transactional
public class BadgeService {

    private final BadgeRepository repository;
    private final PupilBadgeRepository pupilBadgeRepository;

    public BadgeService(BadgeRepository repository, PupilBadgeRepository pupilBadgeRepository) {
        this.repository = repository;
        this.pupilBadgeRepository = pupilBadgeRepository;
    }

    @Transactional(readOnly = true)
    public List<Badge> findAll() {
        return repository.findAll(Sort.by("requiredPoints", "id"));
    }

    @Transactional(readOnly = true)
    public Badge findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Badge " + id + " not found"));
    }

    /** Rule: badge code and name are unique -> 409. */
    public Badge create(BadgeRequest request) {
        String code = request.code().trim();
        String name = request.name().trim();
        if (repository.existsByCode(code)) {
            throw new ConflictException("A badge with code '" + code + "' already exists");
        }
        if (repository.existsByName(name)) {
            throw new ConflictException("A badge named '" + name + "' already exists");
        }
        return repository.save(new Badge(code, name, request.description(), pointsOrZero(request.requiredPoints())));
    }

    /** PUT: replaces the whole badge (fields that are not sent go back to their default). */
    public Badge replace(Long id, BadgeRequest request) {
        Badge badge = findById(id);
        String code = request.code().trim();
        String name = request.name().trim();
        if (repository.existsByCodeAndIdNot(code, id)) {
            throw new ConflictException("A badge with code '" + code + "' already exists");
        }
        if (repository.existsByNameAndIdNot(name, id)) {
            throw new ConflictException("A badge named '" + name + "' already exists");
        }
        badge.setCode(code);
        badge.setName(name);
        badge.setDescription(request.description());
        badge.setRequiredPoints(pointsOrZero(request.requiredPoints()));
        return repository.save(badge);
    }

    /** PATCH: changes only the fields that were sent. */
    public Badge patch(Long id, BadgePatchRequest request) {
        if (request.code() == null && request.name() == null
                && request.description() == null && request.requiredPoints() == null) {
            throw new BadRequestException("At least one field must be provided");
        }
        Badge badge = findById(id);
        if (request.code() != null) {
            String code = request.code().trim();
            if (repository.existsByCodeAndIdNot(code, id)) {
                throw new ConflictException("A badge with code '" + code + "' already exists");
            }
            badge.setCode(code);
        }
        if (request.name() != null) {
            String name = request.name().trim();
            if (repository.existsByNameAndIdNot(name, id)) {
                throw new ConflictException("A badge named '" + name + "' already exists");
            }
            badge.setName(name);
        }
        if (request.description() != null) {
            badge.setDescription(request.description());
        }
        if (request.requiredPoints() != null) {
            badge.setRequiredPoints(request.requiredPoints());
        }
        return repository.save(badge);
    }

    /** Rule: a badge that has been awarded cannot be deleted -> 409. */
    public void delete(Long id) {
        Badge badge = findById(id);
        long awards = pupilBadgeRepository.countByBadgeId(id);
        if (awards > 0) {
            throw new ConflictException("Badge " + id + " has been awarded " + awards
                    + " time(s) and cannot be deleted");
        }
        repository.delete(badge);
    }

    private int pointsOrZero(Integer points) {
        return points == null ? 0 : points;
    }
}
