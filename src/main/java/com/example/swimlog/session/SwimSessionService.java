package com.example.swimlog.session;

import com.example.swimlog.skill.Skill;
import com.example.swimlog.skill.SkillRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class SwimSessionService {

    private final SwimSessionRepository sessionRepository;
    private final SkillRepository skillRepository;

    SwimSessionService(SwimSessionRepository sessionRepository, SkillRepository skillRepository) {
        this.sessionRepository = sessionRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    List<SessionResponse> findBetween(LocalDate from, LocalDate to) {
        return sessionRepository.findBySwimDateBetweenOrderBySwimDateAscCreatedAtAsc(from, to).stream()
                .map(SessionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    SessionResponse findById(Long id) {
        return SessionResponse.from(getSession(id));
    }

    SessionResponse create(SessionRequest request) {
        SwimSession session = SwimSession.create();
        apply(session, request);
        return SessionResponse.from(sessionRepository.save(session));
    }

    SessionResponse update(Long id, SessionRequest request) {
        SwimSession session = getSession(id);
        apply(session, request);
        return SessionResponse.from(session);
    }

    void delete(Long id) {
        sessionRepository.delete(getSession(id));
    }

    private SwimSession getSession(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "기록을 찾을 수 없습니다."));
    }

    private void apply(SwimSession session, SessionRequest request) {
        String memo = request.memo() == null || request.memo().isBlank() ? null : request.memo().strip();
        session.update(request.swimDate(), request.type(), memo, toRatings(request.practices()));
    }

    private Map<Skill, Rating> toRatings(List<SessionRequest.PracticeRequest> practices) {
        Map<Skill, Rating> ratings = new LinkedHashMap<>();
        for (SessionRequest.PracticeRequest practice : practices) {
            Skill skill = skillRepository.findById(practice.skillId())
                    .orElseThrow(() -> badRequest("존재하지 않는 기술입니다."));
            if (ratings.put(skill, practice.rating()) != null) {
                throw badRequest("같은 기술을 두 번 기록할 수 없습니다.");
            }
        }
        return ratings;
    }

    private static ResponseStatusException badRequest(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
