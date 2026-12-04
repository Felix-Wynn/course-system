# 高校选课系统（course-system）

《Web 应用开发》实验一 · 个人独立开发。原生 HTML/CSS/JavaScript + Jakarta Servlet + 自编 DAO + MySQL。

- 应用名：`course-system.war`，部署上下文 `/course-system`
- 入口：`http://localhost:8080/course-system/index.html`
- 架构：View（前端视图）→ Controller（Servlet）→ Service（业务）→ DAO（数据访问）→ MySQL

## 1. 环境与版本

| 项目 | 实际使用版本 | 说明 |
| --- | --- | --- |
| JDK | Temurin OpenJDK 17.0.21.1 LTS（`--release 17`，字节码 major 61） | `pom.xml` 中 `maven.compiler.release=17`，构建与运行均在 JDK 17 下验证 |
| Maven | Apache Maven 3.9.9 | 标准 WAR 项目 |
| Web 容器 | Apache Tomcat 10.1.62 | Jakarta Servlet 6.0 |
| Servlet API | `jakarta.servlet:jakarta.servlet-api:6.0.0`（provided） | 使用 `jakarta.servlet.*`，未使用 `javax.*` |
| 数据库 | MySQL 9.6（MySQL Community Server，独立进程，端口 3306） | 字符集 `utf8mb4` |
| JDBC 驱动 | `com.mysql:mysql-connector-j:9.1.0`（compile scope，打入 WAR） | 无其他第三方运行库 |
| 前端 | 原生 HTML/CSS/JavaScript，Fetch API | 无框架、无 CDN、无 JSON 库 |

除 Tomcat 提供的 Servlet API 与 MySQL 驱动外，项目没有引入任何第三方框架或工具库（无 Spring、MyBatis、Jackson、Gson、Lombok、Vue、jQuery、Bootstrap 等）。JSON 由 Controller 手工序列化。

## 2. 目录结构

```
course-system/
├── pom.xml
├── README.md
├── db/
│   ├── init.sql          # 建库、建表、导入统一实验数据
│   └── README.md         # 初始化顺序与重复执行说明
├── src/main/java/edu/course/
│   ├── controller/       # LoginServlet、CourseServlet、Json（本层私有辅助类）
│   ├── service/          # CourseService
│   ├── dao/              # CourseDao
│   └── model/            # Student、StudentAccount、Course（教师给定公共契约，原样使用）
└── src/main/webapp/
    ├── index.html        # 登录页
    ├── courses.html      # 可选课程页
    ├── css/style.css
    └── js/login.js、courses.js
```

## 3. 数据库初始化

1. 启动本机 MySQL 服务（Windows 服务名以实际安装为准，默认端口 3306）。
2. 执行初始化脚本（会创建 `course_system` 库、`student` 与 `course` 两张表，并导入统一实验数据）：

   ```bash
   mysql -u root -p < db/init.sql
   ```

   脚本末尾会输出一张自检结果表：学生账号 2 条、课程 4 条。

3. 建议创建仅能读实验库的专用账号（脚本末尾以注释给出，替换 `<强密码>` 后执行）：

   ```sql
   CREATE USER IF NOT EXISTS 'course_app'@'localhost' IDENTIFIED BY '<强密码>';
   GRANT SELECT ON course_system.* TO 'course_app'@'localhost';
   ```

4. 连接测试：

   ```bash
   mysql -u course_app -p -e "SELECT COUNT(*) FROM course_system.course;"
   ```

## 4. 数据库连接配置（环境变量）

DAO 不写死连接信息，全部从**启动 Tomcat 的进程环境变量**读取：

| 环境变量 | 示例值 |
| --- | --- |
| `COURSE_DB_URL` | `jdbc:mysql://localhost:3306/course_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true` |
| `COURSE_DB_USER` | `course_app` |
| `COURSE_DB_PASSWORD` | `<你的密码>` |

配置方式（任选其一，修改后必须重启 Tomcat 才生效）：

- **命令行启动**：在 `setenv.bat`（Tomcat 的 `bin` 目录，新建）中写入

  ```bat
  set "COURSE_DB_URL=jdbc:mysql://localhost:3306/course_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
  set "COURSE_DB_USER=course_app"
  set "COURSE_DB_PASSWORD=<你的密码>"
  ```

  注意必须写成 `set "名称=值"` 的引号形式，否则 URL 里的 `&` 会被 cmd 当作命令分隔符。文件保存为 ANSI/GBK 或纯 ASCII，并用 CRLF 换行。

- **IDEA**：Run/Debug Configurations → Tomcat Server → Startup/Connection → 勾选 *Environment Variables* 并逐项填写。
- **Windows 系统环境变量**：设置后需重新打开终端/重启 IDEA 再启动 Tomcat。

## 5. 构建与部署

```bash
mvn clean package
```

产物：`target/course-system.war`。

1. 停止 Tomcat，删除 `webapps/course-system/` 与 `webapps/course-system.war`（避免旧版本残留）。
2. 把 `target/course-system.war` 复制到 `<Tomcat>/webapps/`。
3. 启动 Tomcat（`bin/startup.bat`），等待日志出现 `Deployment of web application archive ... course-system.war has finished`。
4. 访问 `http://localhost:8080/course-system/index.html`。
5. 若 Tomcat 使用非 8080 端口，替换为实际端口；前端全部使用 `./api/...` 相对地址，无需改动代码。

## 6. 测试账号与统一数据

| 学号 | 姓名 | 密码 |
| --- | --- | --- |
| 20260001 | 张三 | demo123 |
| 20260002 | 李四 | demo456 |

课程数据（数据库中 4 门，其中 CS003 剩余名额为 0）：

| courseId | courseName | teacherName | credits | capacity | remaining |
| --- | --- | --- | --- | --- | --- |
| CS001 | Web应用开发 | 王老师 | 3 | 40 | 15 |
| CS002 | 计算机网络 | 李老师 | 4 | 50 | 8 |
| CS003 | 数据库原理 | 张老师 | 3 | 40 | 0 |
| CS004 | 操作系统 | 刘老师 | 4 | 60 | 20 |

## 7. API 简介

所有响应 `Content-Type: application/json; charset=UTF-8`、`Cache-Control: no-store`，顶层固定
`{"code":"...","message":"...","data":...}`。

### POST `./api/login`

请求体：`application/x-www-form-urlencoded; charset=UTF-8`，参数 `studentId`、`password`（各出现一次，非空白）。
不允许把参数放在查询字符串中，也不接受 JSON 请求体。

| 场景 | HTTP | code |
| --- | --- | --- |
| 登录成功 | 200 | `SUCCESS`，data 为 `{studentId, studentName}` |
| 学号不存在 / 密码错误 | 401 | `INVALID_CREDENTIALS` |
| 缺参、空白、重复、错误 Content-Type、带查询字符串 | 400 | `INVALID_PARAMETER` |
| 内部异常（含数据库故障） | 500 | `INTERNAL_ERROR` |

登录成功：旧会话失效 → 新建会话（`studentId` 属性，String）→ 超时 1800 秒。登录失败时旧会话同样被失效。

### GET `./api/courses`

依赖浏览器自动携带的 `JSESSIONID`，不接收学号参数。

| 场景 | HTTP | code |
| --- | --- | --- |
| 已登录 | 200 | `SUCCESS`，data 为 `remaining > 0` 的课程数组，按 courseId 升序 |
| 未登录 / 会话失效 | 401 | `UNAUTHORIZED` |
| 已登录但无可选课程 | 200 | `SUCCESS`，data 为 `[]` |
| 内部异常（含数据库故障） | 500 | `INTERNAL_ERROR` |

### POST `./api/logout`

课程页右上角「退出登录」按钮调用（`fetch`，同源携带 `JSESSIONID`）。销毁当前会话后前端 `location.replace` 回登录页。

| 场景 | HTTP | code |
| --- | --- | --- |
| 已登录退出 | 200 | `SUCCESS`，data 为 `null` |
| 会话已失效（重复退出） | 200 | `SUCCESS`（幂等） |
| 内部异常 | 500 | `INTERNAL_ERROR` |

退出后再访问 `./api/courses` 返回 401，浏览器后退回到课程页也会被 401 逻辑送回登录页。

## 8. 四层职责

| 层 | 实现 | 职责 | 明确不做 |
| --- | --- | --- | --- |
| View | `index.html`、`courses.html`、`css/`、`js/` | 表单、交互、调用 API、渲染表格、加载/空/错误提示 | 不保存账号密码，不做身份验证，不硬编码课程数据 |
| Controller | `LoginServlet`、`CourseServlet`、`LogoutServlet`、`Json` | `@WebServlet` 映射、参数解析、Content-Type 校验、Session 管理（含登录与退出）、状态码与 JSON 响应、异常兜底 500 | 不直接调用 DAO 查询方法，不比对密码，不筛选课程 |
| Service | `CourseService` | 校验学生身份、返回 Student（不含密码）、筛选 `remaining > 0` 并保持 courseId 升序 | 不引用 Servlet/HTTP/Session，不直接维护数据 |
| DAO | `CourseDao` | 读取环境变量、自行建立连接、`PreparedStatement` 查询、结果映射、try-with-resources 释放 | 不做登录校验或筛选规则，不依赖上层，不用内存数据替代查询 |

依赖方向：Controller → Service → DAO，各层只依赖公共 Model 和下一层公开契约。数据库相关代码（SQL、驱动、连接配置）只出现在 `edu.course.dao` 包中。

## 9. 运行截图

| 登录页 | 可选课程页 |
| --- | --- |
| ![登录页](docs/screenshot-login.png) | ![可选课程页](docs/screenshot-courses.png) |

截图使用统一虚构数据，不含真实隐私信息与会话标识（`JSESSIONID` 为 HttpOnly，页面脚本无法读取）。

## 10. 已完成的测试

测试环境：Windows 11 + Temurin JDK 17.0.21.1 + Tomcat 10.1.62 + MySQL 9.6（本机 3306，应用以只读账号 `course_app` 连接）。

| 编号 | 测试内容 | 结果 |
| --- | --- | --- |
| T01 | 20260001 / demo123 登录 | 通过：200、SUCCESS，返回张三，页面跳转课程页 |
| T02 | 20260002 / demo456 登录 | 通过：200、SUCCESS，返回李四 |
| T03 | 正确学号 + 错误密码 | 通过：401、INVALID_CREDENTIALS，无有效会话 |
| T04 | 不存在的学号 | 通过：401、INVALID_CREDENTIALS |
| T05 | 缺密码 / 空白学号 / 重复参数 / 错误 Content-Type / 带查询串 | 通过：均 400、INVALID_PARAMETER |
| T06 | 新会话直接 GET /api/courses | 通过：401、UNAUTHORIZED，无课程数据 |
| T07 | 登录后查询课程 | 通过：200，3 条记录，字段与类型符合规范 |
| T08 | 检查 CS003 与顺序 | 通过：无 CS003，顺序为 CS001、CS002、CS004 |
| T09 | 刷新课程页 | 通过：Cookie 有效，直接显示课程，无需重新登录 |
| T10 | 清除 Cookie 后刷新课程页 | 通过：API 401，页面提示并返回登录页 |
| T11 | 登录成功后再错误登录，再查询课程 | 通过：旧会话被失效，课程接口 401 |
| T12 | 单独检查 DAO 与 Service | 通过：DAO 返回 4 门，Service 返回 3 门，Student 中无密码字段 |
| T13 | 干净环境 Maven 打包 + Tomcat 部署 | 通过：`mvn clean package` 生成 WAR，按 README 初始化后可直接运行 |
| T14 | 数据库把 CS003 的 remaining 改为 1 后查询 | 通过：立即出现 CS003；改回 0 后消失，证明为真实数据库查询 |
| T15 | 停止数据库 / 使用错误连接配置 | 通过：登录与课程接口均 500、INTERNAL_ERROR，未伪装成登录失败或空列表；恢复后正常 |
| T16 | 课程页右上角「退出登录」 | 通过：点击后 POST /api/logout 返回 200 SUCCESS，页面回到登录页；随后查课程 401；重复退出仍 200；未登录直接访问 courses.html 被送回登录页 |

扩展自测：把全部课程 `remaining` 置 0 后，接口返回 `data: []`，页面显示"暂无可选课程"；随后已恢复统一数据。

## 11. 已知问题与说明

- 实验账号密码以明文存储，仅为教学简化，**不可**用于生产系统（生产应使用加盐哈希）。
- `POST /api/login` 只接受 `application/x-www-form-urlencoded`；若前端误发 JSON 请求体会返回 400，这是契约要求的行为。
- 未声明的路径与不支持的 HTTP 方法（如 `GET /api/login`）由 Tomcat 按默认机制返回 404/405（HTML 页面），本实验不要求自定义 JSON 错误页。
- 页面引用静态资源时带 `?v=20261204b` 版本号（`css/style.css?v=...`、`js/courses.js?v=...`）。Tomcat 对静态资源只给 `ETag`/`Last-Modified`，浏览器可能继续用旧的 JS，导致新增的界面交互（如「退出登录」）点击无反应；改版本号可强制刷新。**修改前端文件后记得同步改这个版本号。**
- 会话依赖 Tomcat 默认的 `JSESSIONID` Cookie；重新部署应用会使现有会话失效，需重新登录。
- `db/init.sql` 重复执行会重建 `student`、`course` 两张表并恢复统一数据（不删除数据库本身）。

## 12. 提交物

仓库根目录结构（四个 ZIP 与 `pom.xml`、`README.md` 同级）：

```
仓库根目录/
├── pom.xml
├── README.md
├── .gitignore
├── db/                     # init.sql + 说明，不放真实连接密码
├── src/                    # 完整源码（含公共 model/、webapp/）
├── view.zip
├── controller.zip
├── service.zip
└── dao.zip
```

四个压缩包按指南第 12.2 节只放本层源码，**不含**公共 `model/`、`pom.xml`、`db/`、README、编译产物与驱动 JAR：

| 压缩包 | 来源目录 | 解压后顶层目录 |
| --- | --- | --- |
| `view.zip` | `src/main/webapp/` | `webapp/`（`index.html`、`courses.html`、`css/`、`js/`，纯静态资源） |
| `controller.zip` | `src/main/java/edu/course/controller/` | `controller/` |
| `service.zip` | `src/main/java/edu/course/service/` | `service/` |
| `dao.zip` | `src/main/java/edu/course/dao/` | `dao/` |

自检方式：把四个 ZIP 解压回 `src/` 对应目录，与完整项目的 `model/`、`pom.xml` 一起执行 `mvn clean package`，产出的 WAR 与仓库内构建结果逐条目完全一致（31 个条目，内容哈希无差异），说明压缩包未丢代码、也未夹带测试替代实现。
