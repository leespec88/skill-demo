package com.example.swimlog.session;

import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
class SwimSessionController {

    private final SwimSessionService service;

    SwimSessionController(SwimSessionService service) {
        this.service = service;
    }

    @GetMapping
    List<SessionResponse> list(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return service.findBetween(from, to);
    }

    @GetMapping("/{id}")
    SessionResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    ResponseEntity<SessionResponse> create(@Valid @RequestBody SessionRequest request) {
        SessionResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/sessions/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    SessionResponse update(@PathVariable Long id, @Valid @RequestBody SessionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
