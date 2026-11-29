package tn.esprit.ecoschool.scoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Badge earned by a pupil. pupilId is a plain identifier owned by MS1 (no foreign key);
 * badge is a real relation because Badge belongs to MS4.
 */
@Entity
@Table(name = "pupil_badge",
        uniqueConstraints = @UniqueConstraint(name = "uq_pupil_badge", columnNames = {"pupil_id", "badge_id"}))
public class PupilBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pupil_id", nullable = false, length = 64)
    private String pupilId;

    /** Owning side of the relationship (this table holds the badge_id foreign key). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "badge_id", nullable = false)
    private Badge badge;

    @Column(name = "awarded_at", nullable = false)
    private LocalDateTime awardedAt;

    public PupilBadge() {
    }

    public PupilBadge(String pupilId, Badge badge, LocalDateTime awardedAt) {
        this.pupilId = pupilId;
        this.badge = badge;
        this.awardedAt = awardedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPupilId() { return pupilId; }
    public void setPupilId(String pupilId) { this.pupilId = pupilId; }

    public Badge getBadge() { return badge; }
    public void setBadge(Badge badge) { this.badge = badge; }

    public LocalDateTime getAwardedAt() { return awardedAt; }
    public void setAwardedAt(LocalDateTime awardedAt) { this.awardedAt = awardedAt; }
}
