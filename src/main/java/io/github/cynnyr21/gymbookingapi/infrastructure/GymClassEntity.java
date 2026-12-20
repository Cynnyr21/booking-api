package io.github.cynnyr21.gymbookingapi.infrastructure;


import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "gym_classes")
public class GymClassEntity {
    @Id
    private UUID id;

    private String name;
    private String coach;
    private LocalDateTime startTime;
    private int capacity;

    @ElementCollection
    @CollectionTable(name = "gym_class_members", joinColumns = @JoinColumn(name = "gym_class_id"))
    @Column(name = "email")
    private List<String> members = new ArrayList<>();

    protected GymClassEntity() {
    }

    public GymClassEntity(UUID id, String name, String coach, LocalDateTime startTime, int capacity, List<String> members) {
        this.id = id;
        this.name = name;
        this.coach = coach;
        this.startTime = startTime;
        this.capacity = capacity;
        this.members = new ArrayList<>(members);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCoach() {
        return coach;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<String> getMembers() {
        return members;
    }
}
