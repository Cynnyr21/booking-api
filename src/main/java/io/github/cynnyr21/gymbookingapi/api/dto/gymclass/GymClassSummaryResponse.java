package io.github.cynnyr21.gymbookingapi.api.dto.gymclass;

public record GymClassSummaryResponse(String id, String name, String coach, String startTime, int capacity, int spotsLeft) {
}
