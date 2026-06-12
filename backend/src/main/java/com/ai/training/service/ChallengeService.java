package com.ai.training.service;

import com.ai.training.dto.*;
import com.ai.training.entity.*;
import com.ai.training.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final UserChallengeProgressRepository progressRepository;
    private final PointRecordRepository pointRecordRepository;
    private final UserService userService;
    private final AiEvaluationService aiEvaluationService;

    public Page<ChallengeDto> getChallenges(Pageable pageable) {
        return challengeRepository.findAll(pageable)
                .map(ChallengeDto::fromEntity);
    }

    public Page<ChallengeDto> getChallengesByDifficulty(Challenge.Difficulty difficulty, Pageable pageable) {
        return challengeRepository.findByDifficulty(difficulty, pageable)
                .map(ChallengeDto::fromEntity);
    }

    public ChallengeDto getChallengeById(Long id) {
        Challenge challenge = challengeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("挑战不存在"));
        return ChallengeDto.fromEntity(challenge);
    }

    public List<String> getCategories() {
        return challengeRepository.findDistinctCategory();
    }

    public List<Challenge.Difficulty> getDifficulties() {
        return List.of(Challenge.Difficulty.values());
    }

    @Transactional
    public UserChallengeProgress startChallenge(Long challengeId, User user) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("挑战不存在"));

        // 检查是否已有进度
        var existing = progressRepository.findByUserIdAndChallengeId(user.getId(), challengeId);
        if (existing.isPresent()) {
            return existing.get();
        }

        // 创建新的进度记录
        UserChallengeProgress progress = UserChallengeProgress.builder()
                .user(user)
                .challenge(challenge)
                .status(UserChallengeProgress.ChallengeStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        return progressRepository.save(progress);
    }

    @Transactional
    public UserChallengeProgress submitChallenge(Long challengeId, String answer, User user) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("挑战不存在"));

        UserChallengeProgress progress = progressRepository.findByUserIdAndChallengeId(user.getId(), challengeId)
                .orElseThrow(() -> new RuntimeException("请先开始挑战"));

        if (progress.getStatus() == UserChallengeProgress.ChallengeStatus.COMPLETED) {
            throw new RuntimeException("挑战已完成");
        }

        // 使用AI评估答案
        ChallengeEvaluationResult evaluation = aiEvaluationService.evaluate(challenge, answer);

        // 更新进度
        progress.setSubmission(answer);
        progress.setScore(evaluation.getScore());
        progress.setFeedback(evaluation.getFeedback());
        progress.setStatus(UserChallengeProgress.ChallengeStatus.COMPLETED);
        progress.setCompletedAt(LocalDateTime.now());

        UserChallengeProgress saved = progressRepository.save(progress);

        // 发放积分
        if (evaluation.getScore() >= 60) {
            userService.addPoints(user, challenge.getPoints());

            // 记录积分
            PointRecord record = PointRecord.builder()
                    .user(user)
                    .points(challenge.getPoints())
                    .type(PointRecord.PointType.EARNED)
                    .reason("完成挑战: " + challenge.getTitle())
                    .relatedId(challengeId)
                    .build();
            pointRecordRepository.save(record);
        }

        return saved;
    }

    public List<UserChallengeProgress> getUserProgress(Long userId) {
        return progressRepository.findByUserId(userId);
    }
}
