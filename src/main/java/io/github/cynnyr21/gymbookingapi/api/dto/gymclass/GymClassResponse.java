package io.github.cynnyr21.gymbookingapi.api.dto.gymclass;

import java.util.List;

public record GymClassResponse(String id,
                               GymClassTypeSummaryResponse classType,
                               String coach,
                               String room,
                               String startTime,
                               int capacity,
                               int spotsLeft,
                               List<String> members) {
}
