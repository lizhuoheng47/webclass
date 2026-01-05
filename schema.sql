/*
 * Visual Knowledge Graph System - Database Schema
 * Database: knowledge_graph
 * Version: 5.0 (Integrated with Notebooks & Hierarchy)
 */

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'User ID',
    `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'Login Username',
    `password` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'Password',
    `avatar` longtext COLLATE utf8mb4_general_ci COMMENT 'User Avatar (Base64 or URL)',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation Time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'User Management Table';

-- ----------------------------
-- 2. Table structure for notebooks (New)
-- ----------------------------
DROP TABLE IF EXISTS `notebooks`;

CREATE TABLE `notebooks` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `name` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
    `description` text COLLATE utf8mb4_general_ci,
    `user_id` bigint(20) DEFAULT NULL,
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT 'Knowledge Notebooks';

-- ----------------------------
-- 3. Table structure for nodes (Knowledge Points)
-- ----------------------------
DROP TABLE IF EXISTS `nodes`;

CREATE TABLE `nodes` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `title` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'Node Title',
    `content` text COLLATE utf8mb4_general_ci COMMENT 'Markdown Content',
    `type` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'Category (Concept, Event, etc.)',
    `weight` int(11) DEFAULT '50' COMMENT 'Importance (0-100)',
    `progress` int(11) DEFAULT '0' COMMENT 'Learning Progress (0-100)',

-- Hierarchy Fields
`notebook_id` bigint(20) DEFAULT NULL COMMENT 'Belongs to Notebook',
    `parent_id` bigint(20) DEFAULT NULL COMMENT 'Parent Node ID',
    `level` int(11) DEFAULT 0 COMMENT 'Tree Level (0=Root)',
    `ordering` int(11) DEFAULT 0 COMMENT 'Order among siblings',
    
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_notebook` (`notebook_id`),
    KEY `idx_parent` (`parent_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'Knowledge Nodes';

-- ----------------------------
-- 4. Table structure for links (Relationships)
-- ----------------------------
DROP TABLE IF EXISTS `links`;

CREATE TABLE `links` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `source_id` bigint(20) NOT NULL COMMENT 'Source Node FK',
    `target_id` bigint(20) NOT NULL COMMENT 'Target Node FK',
    `relation_type` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'Relation Name (e.g. Depends On)',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_link` (`source_id`, `target_id`),
    KEY `idx_source` (`source_id`),
    KEY `idx_target` (`target_id`),
    CONSTRAINT `fk_link_source` FOREIGN KEY (`source_id`) REFERENCES `nodes` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_link_target` FOREIGN KEY (`target_id`) REFERENCES `nodes` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'Graph Edges / Relations';

-- ----------------------------
-- 5. Table structure for tags
-- ----------------------------
DROP TABLE IF EXISTS `tags`;

CREATE TABLE `tags` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci;

-- ----------------------------
-- 6. Table structure for node_tags (Many-to-Many)
-- ----------------------------
DROP TABLE IF EXISTS `node_tags`;

CREATE TABLE `node_tags` (
    `node_id` bigint(20) NOT NULL,
    `tag_id` bigint(20) NOT NULL,
    PRIMARY KEY (`node_id`, `tag_id`),
    KEY `fk_tag_id` (`tag_id`),
    CONSTRAINT `fk_nt_node` FOREIGN KEY (`node_id`) REFERENCES `nodes` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_nt_tag` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci;

-- ----------------------------
-- Data Initialization
-- ----------------------------
INSERT INTO
    `users` (`username`, `password`)
VALUES ('admin', 'admin123');

-- Default Notebook
INSERT INTO
    `notebooks` (
        `name`,
        `description`,
        `user_id`,
        `created_at`
    )
VALUES (
        'Default Notebook',
        'My first notebook',
        1,
        NOW()
    );

-- Sample nodes for testing
INSERT INTO `nodes` (`title`, `content`, `type`, `notebook_id`, `parent_id`, `level`, `ordering`) VALUES
('知识图谱', '知识图谱是一种用于表示知识和知识之间关系的数据结构。', 'concept', 1, NULL, 0, 1),
('节点', '节点是知识图谱中的基本单元，代表一个实体或概念。', 'concept', 1, 1, 1, 1),
('关系', '关系表示节点之间的连接，描述了它们之间的联系。', 'concept', 1, 1, 1, 2),
('属性', '属性是节点的特征，描述了节点的具体信息。', 'concept', 1, 1, 1, 3),
('应用', '知识图谱在搜索引擎、推荐系统等领域有广泛应用。', 'application', 1, 1, 1, 4);

SET FOREIGN_KEY_CHECKS = 1;