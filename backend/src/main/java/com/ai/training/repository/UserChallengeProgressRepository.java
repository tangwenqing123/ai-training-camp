package com.ai.training.repository;

import com.ai.training.entity.UserChallengeProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserChallengeProgressRepository extends JpaRepository<UserChallengeProgress, Long> {

    List<UserChallengeProgress> findByUserId(Long userId);

    Optional<UserChallengeProgress> findByUserIdAndChallengeId(Long userId, Long challengeId);

    @Query("SELECT p FROM UserChallengeProgress p WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    List<UserChallengeProgress> findCompletedByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM UserChallengeProgress p WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    Integer countCompletedByUserId(Long userId);
}
