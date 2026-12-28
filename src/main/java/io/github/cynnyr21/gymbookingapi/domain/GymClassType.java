package io.github.cynnyr21.gymbookingapi.domain;

public class GymClassType {
    private static final int MINIMUM_DURATION_IN_MINUTES = 30;
    private final GymClassTypeId id;
    private final String name;
    private final String description;
    private final GymClassLevel level;
    private final int durationMinutes;

    private GymClassType(GymClassTypeId id, String name, String description, GymClassLevel level, int durationMinutes) {
        if (durationMinutes < MINIMUM_DURATION_IN_MINUTES) {
            throw new InvalidDurationException();
        }

        this.id = id;
        this.name = name;
        this.description = description;
        this.level = level;
        this.durationMinutes = durationMinutes;
    }

    public static GymClassType create(String name, String description, GymClassLevel level, int duration) {
        return new GymClassType(GymClassTypeId.generate(), name, description, level, duration);
    }
}
