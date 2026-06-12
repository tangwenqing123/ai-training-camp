# 数据模型

## 概述

本文档详细描述AI程序员技术练兵场项目的核心数据模型。

## 实体定义

### 1. User (用户)

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @Column(unique = true, nullable = false, length = 100)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(length = 500)
    private String avatar;
    
    @Column(nullable = false)
    private Integer points = 0;
    
    @Column(nullable = false)
    private Integer level = 1;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // 关系
    @OneToMany(mappedBy = "user")
    private List<UserChallengeProgress> challengeProgresses;
    
    @OneToMany(mappedBy = "user")
    private List<PointRecord> pointRecords;
    
    @OneToMany(mappedBy = "user")
    private List<UserSkill> skills;
    
    @OneToMany(mappedBy = "user")
    private List<UserAchievement> achievements;
}
```

### 2. Challenge (挑战)

```java
@Entity
@Table(name = "challenges")
public class Challenge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(length = 1000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;
    
    @Column(length = 50)
    private String category;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
    
    @Column(nullable = false)
    private Integer points = 10;
    
    @Column(columnDefinition = "JSON")
    private String testCases;
    
    @Column(columnDefinition = "JSON")
    private String hints;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
```

### 3. LearningPath (学习路径)

```java
@Entity
@Table(name = "learning_paths")
public class LearningPath {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private Integer orderNum;
    
    @Column(length = 500)
    private String thumbnail;
    
    @Column(columnDefinition = "JSON")
    private String skills;
    
    @Column(nullable = false)
    private Boolean published = false;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // 关系
    @OneToMany(mappedBy = "learningPath")
    private List<Skill> skills;
}
```

### 4. Skill (技能)

```java
@Entity
@Table(name = "skills")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(length = 50)
    private String category;
    
    @Column(nullable = false)
    private Integer orderNum;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 关系
    @ManyToOne
    @JoinColumn(name = "learning_path_id")
    private LearningPath learningPath;
}
```

### 5. PointRecord (积分记录)

```java
@Entity
@Table(name = "point_records")
public class PointRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private Integer points;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PointType type;
    
    @Column(nullable = false, length = 200)
    private String reason;
    
    private Long relatedId;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
```

## 枚举类型

```java
public enum Difficulty {
    BEGINNER,    // 入门
    INTERMEDIATE, // 初级
    ADVANCED,    // 中级
    EXPERT      // 高级
}

public enum PointType {
    EARNED,   // 获得
    SPENT     // 消费
}

public enum ChallengeStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLEED
}

public enum ChallengeCategory {
    PROMPT_ENGINEERING,    // 提示词工程
    STRUCTURED_OUTPUT,     // 结构化输出
    AGENT,                 // Agent开发
    RAG                    // RAG知识库
}
```

## 索引设计

```sql
-- 用户表索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_points ON users(points DESC);

-- 挑战表索引
CREATE INDEX idx_challenges_difficulty ON challenges(difficulty);
CREATE INDEX idx_challenges_category ON challenges(category);

-- 用户进度表索引
CREATE INDEX idx_user_progress_user ON user_challenge_progress(user_id);
CREATE INDEX idx_user_progress_challenge ON user_challenge_progress(challenge_id);
CREATE INDEX idx_user_progress_status ON user_challenge_progress(status);

-- 积分记录表索引
CREATE INDEX idx_point_records_user ON point_records(user_id);
CREATE INDEX idx_point_records_created ON point_records(created_at DESC);
```

## 数据验证规则

| 字段 | 规则 |
|------|------|
| username | 3-20字符，字母数字下划线 |
| email | 有效邮箱格式 |
| password | 至少6位 |
| points | >= 0 |
| level | 1-100 |
| progress | 0-100 |
| difficulty | 必须是有效的Difficulty枚举值 |

---

*最后更新: 2026-06-10*
