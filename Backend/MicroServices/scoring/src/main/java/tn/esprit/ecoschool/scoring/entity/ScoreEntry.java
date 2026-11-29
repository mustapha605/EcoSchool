package tn.esprit.ecoschool.scoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One points gain. pupilId and classId are plain identifiers owned by MS1:
 * no foreign key and no relation to another service's table.
 */
@Entity
@Table(name = "score_entry",
        uniqueConstraints = @UniqueConstraint(name = "uq_score_source", columnNames = {"source_type", "source_id"}))
public class ScoreEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pupil_id", nullable = false, length = 64)
    private String pupilId;

    @Column(name = "class_id", nullable = false, length = 64)
    private String classId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private SourceType sourceType;

    @Column(name = "source_id", nullable = false, length = 64)
    private String sourceId;

    @Column(nullable = false)
    private int points;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ScoreEntry() {
    }

    public ScoreEntry(String pupilId, String classId, SourceType sourceType, String sourceId,
                      int points, LocalDateTime createdAt) {
        this.pupilId = pupilId;
        this.classId = classId;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.points = points;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPupilId() { return pupilId; }
    public void setPupilId(String pupilId) { this.pupilId = pupilId; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public SourceType getSourceType() { return sourceType; }
    public void setSourceType(SourceType sourceType) { this.sourceType = sourceType; }

    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
