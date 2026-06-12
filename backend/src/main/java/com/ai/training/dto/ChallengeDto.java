package com.ai.training.dto;

import com.ai.training.entity.Challenge;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChallengeDto {
    private Long id;
    private String title;
    private String description;
    private String difficulty;
    private String category;
    private String content;
    private Integer points;
    private LocalDateTime createdAt;

    public static ChallengeDto fromEntity(Challenge challenge) {
        return ChallengeDto.builder()
                .id(challenge.getId())
                .title(challenge.getTitle())
                .description(challenge.getDescription())
                .difficulty(challenge.getDifficulty().name())
                .category(challenge.getCategory())
                .content(challenge.getContent())
                .points(challenge.getPoints())
                .createdAt(challenge.getCreatedAt())
                .build();
    }
}
