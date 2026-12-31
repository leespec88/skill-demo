package com.example.swimlog.session;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SwimSessionRepository extends JpaRepository<SwimSession, Long> {

    @EntityGraph(attributePaths = "practices.skill")
    List<SwimSession> findBySwimDateBetweenOrderBySwimDateAscCreatedAtAsc(LocalDate from, LocalDate to);
}
