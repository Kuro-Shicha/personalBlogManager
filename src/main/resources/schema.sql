CREATE TABLE IF NOT EXISTS blog_user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'BLOGGER',
    nickname VARCHAR(50) NOT NULL,
    avatar VARCHAR(255),
    intro VARCHAR(255),
    login_fail_count INT DEFAULT 0,
    lock_until DATETIME NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
);

SET @role_column_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'blog_user'
      AND COLUMN_NAME = 'role'
);
SET @role_column_sql := IF(
    @role_column_exists = 0,
    'ALTER TABLE blog_user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''BLOGGER'' AFTER password',
    'SELECT 1'
);
PREPARE add_role_column_stmt FROM @role_column_sql;
EXECUTE add_role_column_stmt;
DEALLOCATE PREPARE add_role_column_stmt;

CREATE TABLE IF NOT EXISTS category (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    user_id INT NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    UNIQUE KEY uk_category_user_name (user_id, name)
);

CREATE TABLE IF NOT EXISTS tag (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    user_id INT NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    UNIQUE KEY uk_tag_user_name (user_id, name)
);

CREATE TABLE IF NOT EXISTS article (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    summary VARCHAR(255),
    content LONGTEXT NOT NULL,
    cover VARCHAR(255),
    category_id INT NOT NULL,
    user_id INT NOT NULL,
    views INT DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS article_tag (
    article_id INT NOT NULL,
    tag_id INT NOT NULL,
    PRIMARY KEY (article_id, tag_id)
);

CREATE TABLE IF NOT EXISTS comment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    article_id INT NOT NULL,
    user_id INT NULL,
    username VARCHAR(50) NOT NULL,
    content VARCHAR(500) NOT NULL,
    create_time DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS operation_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    operation_type VARCHAR(50) NOT NULL,
    operation_content VARCHAR(255) NOT NULL,
    create_time DATETIME NOT NULL
);
