package io.github.cynnyr21.gymbookingapi.domain;

import java.time.LocalDateTime;

public class GymClass {
    private final GymClassId id;
    private final String name;
    private final String coach;
    private final LocalDateTime startTime;
    private final Capacity capacity;

    GymClass(GymClassId id, String name, String coach, LocalDateTime startTime, Capacity capacity) {
        this.id = id;
        this.name = name;
        this.coach = coach;
        this.startTime = startTime;
        this.capacity = capacity;
    }

    public static GymClass create(String name, String coach, LocalDateTime startTime, Capacity capacity, LocalDateTime now) {
        if (startTime.isBefore(now)) {
            throw new ClassInThePastException();
        }
        return new GymClass(GymClassId.generate(), name, coach, startTime, capacity);
    }

    public GymClassId getId() {
        return id;
    }
}
