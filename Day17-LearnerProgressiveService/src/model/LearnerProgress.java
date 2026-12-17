package model;

import java.time.LocalDateTime;

public record LearnerProgress(
        int learnerId,
        String learnerName,
        String email,
        double progressPercent,
        LocalDateTime lastUpdated
) {}