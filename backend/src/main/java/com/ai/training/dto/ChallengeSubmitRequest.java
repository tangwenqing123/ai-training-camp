package com.ai.training.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChallengeSubmitRequest {
    @NotBlank(message = "答案不能为空")
    private String answer;
}
