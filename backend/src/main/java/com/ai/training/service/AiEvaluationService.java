package com.ai.training.service;

import com.ai.training.entity.Challenge;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiEvaluationService {

    private final ChatLanguageModel chatLanguageModel;
    private ChallengeEvaluator challengeEvaluator;

    @PostConstruct
    public void init() {
        this.challengeEvaluator = AiServices.builder(ChallengeEvaluator.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    public ChallengeEvaluationResult evaluate(Challenge challenge, String userAnswer) {
        try {
            String evaluationPrompt = buildEvaluationPrompt(challenge, userAnswer);
            String result = challengeEvaluator.evaluate(evaluationPrompt);
            return parseEvaluationResult(result);
        } catch (Exception e) {
            log.error("AI评估失败: {}", e.getMessage());
            // 如果AI评估失败，返回默认结果
            return ChallengeEvaluationResult.builder()
                    .score(70)
                    .feedback("感谢提交！AI评估服务暂时不可用，但您的提交已成功记录。")
                    .build();
        }
    }

    private String buildEvaluationPrompt(Challenge challenge, String userAnswer) {
        return String.format("""
                你是一个AI编程教练，需要评估用户在挑战中的表现。

                ## 挑战信息
                标题: %s
                难度: %s
                分类: %s

                ## 挑战内容
                %s

                ## 用户答案
                %s

                ## 评分标准
                - 代码质量: 40%%

                - AI框架使用正确性: 30%%
                - 最佳实践: 20%%
                - 创新性: 10%%

                ## 输出要求
                请严格按照以下JSON格式输出你的评估结果:
                ```json
                {
                  "score": 0-100的整数分数,
                  "feedback": "具体的反馈意见"
                }
                ```
                请直接输出JSON，不要包含其他内容。
                """,
                challenge.getTitle(),
                challenge.getDifficulty(),
                challenge.getCategory(),
                challenge.getContent(),
                userAnswer
        );
    }

    private ChallengeEvaluationResult parseEvaluationResult(String result) {
        try {
            // 简单解析JSON结果
            // 实际项目中可以使用Jackson或Gson来解析
            int score = extractScore(result);
            String feedback = extractFeedback(result);

            return ChallengeEvaluationResult.builder()
                    .score(score)
                    .feedback(feedback)
                    .build();
        } catch (Exception e) {
            log.error("解析评估结果失败: {}", e.getMessage());
            return ChallengeEvaluationResult.builder()
                    .score(60)
                    .feedback("评估结果解析失败，但您的提交已记录。")
                    .build();
        }
    }

    private int extractScore(String result) {
        try {
            String[] lines = result.split("\n");
            for (String line : lines) {
                if (line.contains("\"score\"")) {
                    String num = line.replaceAll("[^0-9]", "");
                    return Integer.parseInt(num.isEmpty() ? "60" : num);
                }
            }
            return 60;
        } catch (Exception e) {
            return 60;
        }
    }

    private String extractFeedback(String result) {
        try {
            int start = result.indexOf("\"feedback\"");
            if (start >= 0) {
                int colon = result.indexOf(":", start);
                int quote1 = result.indexOf("\"", colon);
                int quote2 = result.indexOf("\"", quote1 + 1);
                return result.substring(quote1 + 1, quote2);
            }
            return "评估完成";
        } catch (Exception e) {
            return "评估完成";
        }
    }

    // 内部接口 - 使用LangChain4j的AiServices
    interface ChallengeEvaluator {
        String evaluate(String prompt);
    }
}
