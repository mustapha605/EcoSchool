package tn.esprit.ecoschool.scoring.entity;

import jakarta.persistence.*;

/** Badge definition. Code and name are unique. */
@Entity
@Table(name = "badge")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(name = "required_points", nullable = false)
    private int requiredPoints;

    public Badge() {
    }

    public Badge(String code, String name, String description, int requiredPoints) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.requiredPoints = requiredPoints;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getRequiredPoints() { return requiredPoints; }
    public void setRequiredPoints(int requiredPoints) { this.requiredPoints = requiredPoints; }
}
