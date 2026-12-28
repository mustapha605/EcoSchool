package com.awd.quiz.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "pupil_id", nullable = false)
    private Long pupilId;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int total;

    @Column(nullable = false)
    private boolean passed;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    public QuizAttempt() {
    }

    public QuizAttempt(Long quizId, Long pupilId, Long classId, int score, int total,
                       boolean passed, int pointsAwarded, Instant submittedAt) {
        this.quizId = quizId;
        this.pupilId = pupilId;
        this.classId = classId;
        this.score = score;
        this.total = total;
        this.passed = passed;
        this.pointsAwarded = pointsAwarded;
        this.submittedAt = submittedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public Long getPupilId() { return pupilId; }
    public void setPupilId(Long pupilId) { this.pupilId = pupilId; }

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }

    public int getPointsAwarded() { return pointsAwarded; }
    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }

    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
}
