package com.bank.eip.api.announcement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record CreateAnnouncementRequest(
    @NotBlank String title,
    @NotBlank String summary,
    @NotBlank String content,
    @NotNull OffsetDateTime effectiveFrom,
    @NotNull OffsetDateTime effectiveTo,
    String targetAudience
) {
}
