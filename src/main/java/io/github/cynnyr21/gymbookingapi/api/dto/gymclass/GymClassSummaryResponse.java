package io.github.cynnyr21.gymbookingapi.api.dto.gymclass;

public record GymClassSummaryResponse(String id, String classTypeId, String coach, String room, String startTime, int capacity, int spotsLeft) {
}
