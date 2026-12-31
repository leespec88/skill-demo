package com.example.swimlog.session;

import com.example.swimlog.skill.Skill;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Practice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id")
    private SwimSession session;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Enumerated(EnumType.STRING)
    private Rating rating;

    protected Practice() {
    }

    Practice(SwimSession session, Skill skill, Rating rating) {
        this.session = session;
        this.skill = skill;
        this.rating = rating;
    }

    Skill getSkill() {
        return skill;
    }

    Rating getRating() {
        return rating;
    }

    void changeRating(Rating rating) {
        this.rating = rating;
    }
}
