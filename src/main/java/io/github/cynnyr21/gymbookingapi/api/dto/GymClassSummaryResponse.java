package io.github.cynnyr21.gymbookingapi.api.dto;

public record GymClassSummaryResponse(String id, String name, String coach, String startTime, int capacity, int spotsLeft) {
}
