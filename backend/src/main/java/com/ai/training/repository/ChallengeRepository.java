package com.ai.training.repository;

import com.ai.training.entity.Challenge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    Page<Challenge> findAll(Pageable pageable);

    Page<Challenge> findByDifficulty(Challenge.Difficulty difficulty, Pageable pageable);

    Page<Challenge> findByCategory(String category, Pageable pageable);

    @Query("SELECT DISTINCT c.category FROM Challenge c WHERE c.category IS NOT NULL")
    List<String> findDistinctCategory();

    List<Challenge> findByCategoryOrderByCreatedAtDesc(String category);
}
