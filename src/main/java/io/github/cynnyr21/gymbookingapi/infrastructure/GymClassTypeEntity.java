package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "gym_class_types")
public class GymClassTypeEntity {
    @Id
    private UUID id;
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private GymClassLevel level;
    private int durationMinutes;

    protected GymClassTypeEntity() {
    }

    public GymClassTypeEntity(UUID id, String name, String description, GymClassLevel level, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.level = level;
        this.durationMinutes = durationMinutes;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public GymClassLevel getLevel() {
        return level;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}
