/*
 * Visual Knowledge Graph System - Database Schema
 * Database: knowledge_graph
 * Version: 2.0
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
    `password` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'Hashed Password',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation Time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'User Management Table';

-- ----------------------------
-- 2. Table structure for nodes (Knowledge Points)
-- ----------------------------
DROP TABLE IF EXISTS `nodes`;

CREATE TABLE `nodes` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `title` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'Node Title',
    `content` text COLLATE utf8mb4_general_ci COMMENT 'Markdown Content',
    `type` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'Category (Concept, Event, etc.)',
    `weight` int(11) DEFAULT '50' COMMENT 'Importance (0-100)',
    `progress` int(11) DEFAULT '0' COMMENT 'Learning Progress (0-100)',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'Knowledge Nodes';

-- ----------------------------
-- 3. Table structure for links (Relationships)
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
-- 4. Table structure for tags
-- ----------------------------
DROP TABLE IF EXISTS `tags`;

CREATE TABLE `tags` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci;

-- ----------------------------
-- 5. Table structure for node_tags (Many-to-Many)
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
-- Data Initialization (Optional Demo Data)
-- ----------------------------
INSERT INTO
    `users` (`username`, `password`)
VALUES ('admin', 'admin123');
-- Note: Password logic in code might expect raw or hash based on implementation

SET FOREIGN_KEY_CHECKS = 1;