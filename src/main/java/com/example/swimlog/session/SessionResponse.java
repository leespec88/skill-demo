package com.example.swimlog.session;

import com.example.swimlog.skill.Skill;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record SessionResponse(
        Long id,
        LocalDate swimDate,
        SessionType type,
        String memo,
        List<PracticeResponse> practices) {

    public record PracticeResponse(Long skillId, String skillName, Rating rating) {
    }

    static SessionResponse from(SwimSession session) {
        List<PracticeResponse> practices = session.getPractices().stream()
                .sorted(Comparator.comparingInt((Practice practice) -> practice.getSkill().getSortOrder())
                        .thenComparing(practice -> practice.getSkill().getId()))
                .map(practice -> {
                    Skill skill = practice.getSkill();
                    return new PracticeResponse(skill.getId(), skill.getName(), practice.getRating());
                })
                .toList();
        return new SessionResponse(
                session.getId(), session.getSwimDate(), session.getType(), session.getMemo(), practices);
    }
}
