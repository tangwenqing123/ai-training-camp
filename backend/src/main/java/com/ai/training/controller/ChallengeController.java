package com.ai.training.controller;

import com.ai.training.dto.*;
import com.ai.training.entity.Challenge;
import com.ai.training.entity.User;
import com.ai.training.entity.UserChallengeProgress;
import com.ai.training.service.ChallengeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/challenges")
@RequiredArgsConstructor
public class ChallengeController {

    private final ChallengeService challengeService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ChallengeDto>>> getChallenges(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Page<ChallengeDto> challenges = challengeService.getChallenges(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(challenges));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChallengeDto>> getChallengeById(@PathVariable Long id) {
        ChallengeDto challenge = challengeService.getChallengeById(id);
        return ResponseEntity.ok(ApiResponse.success(challenge));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        List<String> categories = challengeService.getCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/difficulties")
    public ResponseEntity<ApiResponse<List<String>>> getDifficulties() {
        List<String> difficulties = challengeService.getDifficulties().stream()
                .map(Challenge.Difficulty::name)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(difficulties));
    }

    @GetMapping("/my-progress")
    public ResponseEntity<ApiResponse<List<UserChallengeProgress>>> getMyProgress(
            @AuthenticationPrincipal User user) {
        List<UserChallengeProgress> progress = challengeService.getUserProgress(user.getId());
        return ResponseEntity.ok(ApiResponse.success(progress));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<UserChallengeProgress>> startChallenge(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        UserChallengeProgress progress = challengeService.startChallenge(id, user);
        return ResponseEntity.ok(ApiResponse.success("挑战已开始", progress));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<UserChallengeProgress>> submitChallenge(
            @PathVariable Long id,
            @Valid @RequestBody ChallengeSubmitRequest request,
            @AuthenticationPrincipal User user) {
        UserChallengeProgress progress = challengeService.submitChallenge(id, request.getAnswer(), user);
        return ResponseEntity.ok(ApiResponse.success("提交成功", progress));
    }
}
