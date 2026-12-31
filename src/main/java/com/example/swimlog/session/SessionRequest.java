package com.example.swimlog.session;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record SessionRequest(
        @NotNull @PastOrPresent LocalDate swimDate,
        @NotNull SessionType type,
        @Size(max = 200) String memo,
        @NotNull List<@NotNull @Valid PracticeRequest> practices) {

    public record PracticeRequest(@NotNull Long skillId, @NotNull Rating rating) {
    }
}
