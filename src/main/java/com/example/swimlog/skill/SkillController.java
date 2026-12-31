package com.example.swimlog.skill;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/skills")
class SkillController {

    private final SkillRepository skillRepository;

    SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @GetMapping
    List<SkillResponse> list() {
        return skillRepository.findByActiveTrueOrderBySortOrderAscIdAsc().stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName(), skill.getCategory()))
                .toList();
    }

    record SkillResponse(Long id, String name, String category) {
    }
}
