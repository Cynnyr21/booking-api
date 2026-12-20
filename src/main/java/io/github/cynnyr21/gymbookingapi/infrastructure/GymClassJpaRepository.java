package io.github.cynnyr21.gymbookingapi.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GymClassJpaRepository extends JpaRepository<GymClassEntity, UUID> {
}
