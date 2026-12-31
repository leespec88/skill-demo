package com.example.swimlog.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SettingsController {

    private final int weeklyGoal;

    SettingsController(@Value("${swimlog.weekly-goal}") int weeklyGoal) {
        this.weeklyGoal = weeklyGoal;
    }

    @GetMapping("/api/settings")
    Settings settings() {
        return new Settings(weeklyGoal);
    }

    record Settings(int weeklyGoal) {
    }
}
