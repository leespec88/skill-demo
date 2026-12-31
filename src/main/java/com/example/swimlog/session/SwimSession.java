package com.example.swimlog.session;

import com.example.swimlog.skill.Skill;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
public class SwimSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate swimDate;

    @Enumerated(EnumType.STRING)
    private SessionType type;

    private String memo;

    private Instant createdAt;

    private Instant updatedAt;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Practice> practices = new ArrayList<>();

    protected SwimSession() {
    }

    static SwimSession create() {
        SwimSession session = new SwimSession();
        session.createdAt = Instant.now();
        return session;
    }

    void update(LocalDate swimDate, SessionType type, String memo, Map<Skill, Rating> ratings) {
        this.swimDate = swimDate;
        this.type = type;
        this.memo = memo;
        this.updatedAt = Instant.now();
        replacePractices(ratings);
    }

    // 전부 지우고 다시 넣으면 insert가 delete보다 먼저 실행되어 unique 제약을 위반하므로, 기존 항목은 갱신한다.
    private void replacePractices(Map<Skill, Rating> ratings) {
        practices.removeIf(practice -> !ratings.containsKey(practice.getSkill()));
        ratings.forEach((skill, rating) -> practices.stream()
                .filter(practice -> practice.getSkill().equals(skill))
                .findFirst()
                .ifPresentOrElse(
                        practice -> practice.changeRating(rating),
                        () -> practices.add(new Practice(this, skill, rating))));
    }

    Long getId() {
        return id;
    }

    LocalDate getSwimDate() {
        return swimDate;
    }

    SessionType getType() {
        return type;
    }

    String getMemo() {
        return memo;
    }

    List<Practice> getPractices() {
        return practices;
    }
}
