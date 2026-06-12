package com.ai.training.dto;

import com.ai.training.entity.Challenge;
import com.ai.training.entity.UserChallengeProgress;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserChallengeProgressDto {
    private Long id;
    private Long userId;
    private Long challengeId;
    private String challengeTitle;
    private String status;
    private Integer score;
    private String feedback;
    private String submission;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static UserChallengeProgressDto fromEntity(UserChallengeProgress progress) {
        return UserChallengeProgressDto.builder()
                .id(progress.getId())
                .userId(progress.getUser() != null ? progress.getUser().getId() : null)
                .challengeId(progress.getChallenge() != null ? progress.getChallenge().getId() : null)
                .challengeTitle(progress.getChallenge() != null ? progress.getChallenge().getTitle() : "")
                .status(progress.getStatus().name())
                .score(progress.getScore())
                .feedback(progress.getFeedback())
                .submission(progress.getSubmission())
                .startedAt(progress.getStartedAt())
                .completedAt(progress.getCompletedAt())
                .build();
    }
}
