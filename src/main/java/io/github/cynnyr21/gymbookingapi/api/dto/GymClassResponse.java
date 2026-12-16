package io.github.cynnyr21.gymbookingapi.api.dto;

import java.util.ArrayList;
import java.util.List;

public record GymClassResponse(String id, String name, String coach, String startTime, int capacity, int spotsLeft,
                               List<String> members) {
}
