# db 目录说明

本目录只存放数据库初始化资料，**不放真实连接密码**。

## 文件

| 文件 | 作用 |
| --- | --- |
| `init.sql` | 创建 `course_system` 库、`student` 与 `course` 表，并导入第 6.2 节统一实验数据 |

## 执行顺序

1. 确认 MySQL 服务已启动（默认端口 3306）。
2. 执行脚本：

   ```bash
   mysql -u root -p < init.sql
   ```

   或在 MySQL Workbench / Navicat 中整份执行。

3. 脚本结束时会输出自检结果：`学生账号 2`、`课程 4`。

## 重复执行注意事项

- 脚本开头是 `CREATE DATABASE IF NOT EXISTS`，不会删除数据库本身。
- 脚本会 `DROP TABLE IF EXISTS course` / `student` 后重建，因此**重复执行会清空这两张实验表并恢复统一数据**，适合验收前复位。
- 只影响 `course_system` 库内的这两张表，不影响其他库或其他表。
- README 第 10 节 T14 测试（临时修改 CS003 的 remaining）结束后，重新执行本脚本即可恢复统一数据。

## 连接配置

连接信息不写入本目录，由启动 Tomcat 的进程环境变量提供：

- `COURSE_DB_URL`
- `COURSE_DB_USER`
- `COURSE_DB_PASSWORD`

详见项目根目录 `README.md` 第 4 节。

## 表结构选择说明

表名、字段名由本人自定（实验允许），与 `edu.course.dao.CourseDao` 中的 SQL 一一对应：

- `student(student_id, student_name, password)`，主键 `student_id`
- `course(course_id, course_name, teacher_name, credits, capacity, remaining)`，主键 `course_id`

约束：剩余名额 `0 <= remaining <= capacity`，学号与课程编号唯一，字符集 `utf8mb4` 保证中文正常存储。
