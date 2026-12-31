package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;

import java.time.LocalDate;

public record GymClassFilter(GymClassTypeId classTypeId, String coach, LocalDate date) {
    public boolean matches(GymClass gymClass) {
        return matchesClassType(gymClass) && matchesCoach(gymClass) && matchesDate(gymClass);
    }

    private boolean matchesClassType(GymClass gymClass) {
        return classTypeId == null || gymClass.getClassTypeId().equals(classTypeId);
    }

    private boolean matchesCoach(GymClass gymClass) {
        return coach == null || gymClass.getCoach().equalsIgnoreCase(coach);
    }

    private boolean matchesDate(GymClass gymClass) {
        return date == null || gymClass.getStartTime().toLocalDate().equals(date);
    }
}
