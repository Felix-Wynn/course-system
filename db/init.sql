-- =====================================================================
-- 高校选课系统 · 实验一 数据库初始化脚本（MySQL 8.0 / 9.x）
-- 文件编码：UTF-8
--
-- 执行方式（任选其一）：
--   1) 命令行：mysql -u root -p < db/init.sql
--   2) 客户端：在 MySQL Workbench / Navicat 中整份执行本文件
--
-- 执行顺序：只需执行本文件一次，顺序为 建库 → 建表 → 导入统一实验数据。
-- 重复执行说明：脚本先 DROP 再 CREATE 实验表 student、course，会清空并重建
-- 这两张表的数据；不会删除数据库本身，也不会影响该库以外的任何数据。
-- 表结构与第 6.2 节统一实验数据完全一致，导入后可直接用于验收测试。
-- 注意：本文件不包含真实连接密码；数据库账号与密码请在启动 Tomcat 时通过
-- 环境变量 COURSE_DB_USER / COURSE_DB_PASSWORD 传入。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS course_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE course_system;

-- 先删除实验表，保证脚本可重复执行
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;

-- ------------------------- 学生账号表 -------------------------
CREATE TABLE student (
    student_id   VARCHAR(20)  NOT NULL COMMENT '学号',
    student_name VARCHAR(50)  NOT NULL COMMENT '姓名',
    password     VARCHAR(64)  NOT NULL COMMENT '实验用明文密码（仅教学用途）',
    PRIMARY KEY (student_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT '学生实验账号';

-- ------------------------- 课程表 -------------------------
CREATE TABLE course (
    course_id    VARCHAR(20)  NOT NULL COMMENT '课程编号',
    course_name  VARCHAR(100) NOT NULL COMMENT '课程名称',
    teacher_name VARCHAR(50)  NOT NULL COMMENT '教师姓名',
    credits      INT          NOT NULL COMMENT '学分',
    capacity     INT          NOT NULL COMMENT '课程容量',
    remaining    INT          NOT NULL COMMENT '剩余名额',
    PRIMARY KEY (course_id),
    CONSTRAINT chk_course_credits   CHECK (credits > 0),
    CONSTRAINT chk_course_capacity  CHECK (capacity >= 0),
    CONSTRAINT chk_course_remaining CHECK (remaining >= 0 AND remaining <= capacity)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT '课程与名额';

-- ------------------------- 统一实验数据（第 6.2 节） -------------------------
INSERT INTO student (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456');

-- 注意：CS003 剩余名额为 0，DAO 必须仍然返回它，由 Service 过滤
INSERT INTO course (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
    ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
    ('CS002', '计算机网络',  '李老师', 4, 50,  8),
    ('CS003', '数据库原理',  '张老师', 3, 40,  0),
    ('CS004', '操作系统',    '刘老师', 4, 60, 20);

-- ------------------------- 可选：创建最小权限的专用账号 -------------------------
-- 推荐用仅能访问实验库的账号运行 Web 应用，不建议使用 root。
-- 请把 <强密码> 换成自己的密码，并在启动 Tomcat 时使用同样的值。
--
-- CREATE USER IF NOT EXISTS 'course_app'@'localhost' IDENTIFIED BY '<强密码>';
-- GRANT SELECT ON course_system.* TO 'course_app'@'localhost';
-- FLUSH PRIVILEGES;

-- ------------------------- 初始化结果自检 -------------------------
SELECT '学生账号' AS 表名, COUNT(*) AS 记录数 FROM student
UNION ALL
SELECT '课程', COUNT(*) FROM course;
