package io.github.cynnyr21.gymbookingapi.api.dto;

public record CreateGymClassRequest(String name, String coach, String startTime, int capacity) {
}
