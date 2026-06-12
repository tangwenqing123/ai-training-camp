package com.ai.training.config;

import com.ai.training.entity.Challenge;
import com.ai.training.repository.ChallengeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ChallengeRepository challengeRepository;

    @Override
    public void run(String... args) {
        if (challengeRepository.count() == 0) {
            log.info("初始化挑战数据...");

            List<Challenge> challenges = List.of(
                Challenge.builder()
                    .title("提示词优化 - 提取关键信息")
                    .description("编写一个提示词，从用户输入中提取关键信息")
                    .content("## 挑战内容\n\n用户会输入一段文本，你需要提取其中的：\n\n1. 人名\n2. 日期\n3. 地点\n\n请用JSON格式输出。\n\n## 示例\n\n输入: \"张三在2024年1月1日去了北京\"\n\n输出: {\"name\":\"张三\",\"date\":\"2024-01-01\",\"location\":\"北京\"}")
                    .difficulty(Challenge.Difficulty.BEGINNER)
                    .category("PROMPT_ENGINEERING")
                    .points(10)
                    .build(),

                Challenge.builder()
                    .title("结构化输出 - JSON Schema")
                    .description("使用JSON Schema定义输出格式")
                    .content("## 挑战内容\n\n创建一个提示词，让AI根据用户输入的电子产品评论，输出结构化的评价信息。\n\n## 要求\n\n输出必须包含以下字段：\n- product_name: 产品名称\n- rating: 评分(1-5)\n- pros: 优点数组\n- cons: 缺点数组\n- summary: 总结(50字内)")
                    .difficulty(Challenge.Difficulty.INTERMEDIATE)
                    .category("STRUCTURED_OUTPUT")
                    .points(20)
                    .build(),

                Challenge.builder()
                    .title("Agent开发 - 任务规划")
                    .description("设计一个能够规划任务的Agent提示词")
                    .content("## 挑战内容\n\n设计一个Agent的system prompt，使其能够：\n\n1. 理解用户的目标\n2. 将大目标分解为小步骤\n3. 按顺序执行步骤\n4. 报告最终结果\n\n请以旅行规划为例展示Agent的工作方式。")
                    .difficulty(Challenge.Difficulty.ADVANCED)
                    .category("AGENT")
                    .points(30)
                    .build(),

                Challenge.builder()
                    .title("RAG知识库 - 问答系统")
                    .description("构建一个基于知识库的问答系统")
                    .content("## 挑战内容\n\n设计一个提示词，使其能够：\n\n1. 根据提供的上下文回答问题\n2. 如果上下文中没有相关信息，明确告知用户\n3. 引用相关的上下文来源\n\n## 示例上下文\n\n用户提供公司产品文档，Agent需要基于文档回答用户问题。")
                    .difficulty(Challenge.Difficulty.ADVANCED)
                    .category("RAG")
                    .points(30)
                    .build(),

                Challenge.builder()
                    .title("提示词工程 - 角色扮演")
                    .description("创建一个角色扮演的提示词")
                    .content("## 挑战内容\n\n设计一个提示词，让AI扮演一个专业的代码审查员。\n\n## 要求\n\n- 审查代码风格\n- 指出潜在问题\n- 提供改进建议\n- 评分(1-10)")
                    .difficulty(Challenge.Difficulty.INTERMEDIATE)
                    .category("PROMPT_ENGINEERING")
                    .points(20)
                    .build(),

                Challenge.builder()
                    .title("结构化输出 - YAML格式")
                    .description("使用YAML格式输出结构化数据")
                    .content("## 挑战内容\n\n创建一个提示词，将用户输入的会议记录转换为YAML格式。\n\n## 要求\n\n输出应包含：\n- meeting_title: 会议标题\n- date: 日期\n- attendees: 参会人数组\n- agenda: 议程数组\n- action_items: 待办事项数组(包含负责人)")
                    .difficulty(Challenge.Difficulty.BEGINNER)
                    .category("STRUCTURED_OUTPUT")
                    .points(10)
                    .build()
            );

            challengeRepository.saveAll(challenges);
            log.info("挑战数据初始化完成，共 {} 条", challenges.size());
        }
    }
}
