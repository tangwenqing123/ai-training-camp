package com.ai.training.repository;

import com.ai.training.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u ORDER BY u.points DESC")
    List<User> findTopUsersByPoints(Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.points >= :minPoints ORDER BY u.points ASC")
    List<User> findUsersByMinPoints(Integer minPoints);
}
