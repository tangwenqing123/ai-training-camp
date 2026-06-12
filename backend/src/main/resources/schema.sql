-- AI程序员技术练兵场数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_training_camp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_training_camp;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    avatar VARCHAR(500),
    points INT NOT NULL DEFAULT 0,
    level INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_email (email),
    INDEX idx_users_points (points)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 挑战表
CREATE TABLE IF NOT EXISTS challenges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    difficulty VARCHAR(20) NOT NULL,
    category VARCHAR(50),
    content TEXT NOT NULL,
    points INT NOT NULL DEFAULT 10,
    test_cases JSON,
    hints JSON,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_challenges_difficulty (difficulty),
    INDEX idx_challenges_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户挑战进度表
CREATE TABLE IF NOT EXISTS user_challenge_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    challenge_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    score INT,
    feedback TEXT,
    submission TEXT,
    started_at DATETIME,
    completed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE,
    INDEX idx_progress_user (user_id),
    INDEX idx_progress_challenge (challenge_id),
    INDEX idx_progress_status (status),
    UNIQUE KEY uk_user_challenge (user_id, challenge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 学习路径表
CREATE TABLE IF NOT EXISTS learning_paths (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    order_num INT NOT NULL,
    thumbnail VARCHAR(500),
    skills JSON,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_paths_order (order_num)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 技能表
CREATE TABLE IF NOT EXISTS skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    category VARCHAR(50),
    order_num INT NOT NULL,
    learning_path_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (learning_path_id) REFERENCES learning_paths(id) ON DELETE SET NULL,
    INDEX idx_skills_category (category),
    INDEX idx_skills_path (learning_path_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户技能表
CREATE TABLE IF NOT EXISTS user_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    mastered BOOLEAN NOT NULL DEFAULT FALSE,
    progress INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    INDEX idx_user_skills_user (user_id),
    INDEX idx_user_skills_skill (skill_id),
    UNIQUE KEY uk_user_skill (user_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 积分记录表
CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(10) NOT NULL,
    reason VARCHAR(200) NOT NULL,
    related_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_point_records_user (user_id),
    INDEX idx_point_records_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 成就表
CREATE TABLE IF NOT EXISTS achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    icon VARCHAR(50),
    points INT NOT NULL DEFAULT 0,
    condition JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户成就表
CREATE TABLE IF NOT EXISTS user_achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    achievement_id BIGINT NOT NULL,
    unlocked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (achievement_id) REFERENCES achievements(id) ON DELETE CASCADE,
    INDEX idx_user_achievements_user (user_id),
    INDEX idx_user_achievements_achievement (achievement_id),
    UNIQUE KEY uk_user_achievement (user_id, achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入示例挑战数据
INSERT INTO challenges (title, description, difficulty, category, content, points) VALUES
('提示词基础入门', '学习如何编写有效的提示词', 'BEGINNER', 'PROMPT_ENGINEERING',
 '## 挑战目标\n\n编写一个提示词，让AI能够正确回答用户关于天气的问题。\n\n## 要求\n\n1. 提示词需要包含角色定义\n2. 需要包含输出格式要求\n3. 提示词应确保回答准确且友好\n\n## 示例问题\n\n北京今天天气怎么样？', 10),

('结构化输出实战', '使用LangChain4j实现结构化输出', 'INTERMEDIATE', 'STRUCTURED_OUTPUT',
 '## 挑战目标\n\n使用LangChain4j的Structured Output功能，让AI返回JSON格式的用户信息。\n\n## 要求\n\n1. 定义UserInfo记录类型\n2. 使用AiServices创建服务\n3. 实现从自然语言提取用户信息并转换为结构化输出', 30),

('Agent开发入门', '构建一个简单的AI Agent', 'ADVANCED', 'AGENT',
 '## 挑战目标\n\n使用LangChain4j构建一个可以帮助用户查询天气的Agent。\n\n## 要求\n\n1. 定义Agent的工具(查询天气API)\n2. 实现Agent的思考循环\n3. 处理Agent的输出和反馈', 50),

('RAG知识库实战', '构建基于RAG的问答系统', 'INTERMEDIATE', 'RAG',
 '## 挑战目标\n\n使用LangChain4j的RAG功能，构建一个文档问答系统。\n\n## 要求\n\n1. 加载文档到向量存储\n2. 实现语义搜索\n3. 构建问答链', 40);

-- 插入示例学习路径
INSERT INTO learning_paths (title, description, order_num, is_published) VALUES
('AI应用开发入门', '从零开始学习AI应用开发基础', 1, TRUE),
('提示词工程进阶', '深入学习提示词工程技巧', 2, TRUE),
('Agent开发实战', '掌握Agent开发技能', 3, TRUE);

-- 插入示例技能
INSERT INTO skills (name, description, category, order_num, learning_path_id) VALUES
('提示词基础', '了解提示词的基本概念和组成', 'PROMPT_ENGINEERING', 1, 1),
('Few-Shot学习', '掌握Few-Shot提示技巧', 'PROMPT_ENGINEERING', 2, 1),
('结构化输出', '学会使用结构化输出', 'STRUCTURED_OUTPUT', 3, 1),
('Agent基础', '了解Agent的工作原理', 'AGENT', 1, 3),
('工具使用', 'Agent如何调用工具', 'AGENT', 2, 3),
('RAG基础', 'RAG基本概念和架构', 'RAG', 1, 2);

-- 插入示例成就
INSERT INTO achievements (name, description, icon, points, condition) VALUES
('首次挑战', '完成你的第一个挑战', 'trophy', 20, '{"type": "challenges_completed", "count": 1}'),
('学习达人', '完成10个挑战', 'star', 50, '{"type": "challenges_completed", "count": 10}'),
('提示词专家', '完成所有提示词相关挑战', 'award', 100, '{"type": "category_completed", "category": "PROMPT_ENGINEERING"}'),
('积分达人', '累计获得1000积分', 'medal', 100, '{"type": "points_total", "count": 1000}');
