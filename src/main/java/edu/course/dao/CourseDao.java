package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问层：自行维护数据库连接、SQL 与结果集映射，仅向 Service 暴露两个查询方法。
 * 连接信息统一从进程环境变量读取，不在代码中写死。
 */
public class CourseDao {

    private static final String ENV_URL = "COURSE_DB_URL";
    private static final String ENV_USER = "COURSE_DB_USER";
    private static final String ENV_PASSWORD = "COURSE_DB_PASSWORD";

    private static final String SQL_FIND_STUDENT =
            "SELECT student_id, student_name, password FROM student WHERE BINARY student_id = BINARY ?";

    private static final String SQL_FIND_ALL_COURSES =
            "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                    + "FROM course ORDER BY course_id ASC";

    /*
     * 在 Web 容器中，DriverManager 的自动驱动发现依赖线程上下文类加载器，
     * 首次调用可能发生在系统类加载器下，导致 WEB-INF/lib 中的驱动未被注册。
     * 这里显式加载驱动类，确保 DriverManager 能识别 jdbc:mysql: URL。
     */
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("未找到 MySQL JDBC 驱动，请确认 mysql-connector-j 已打包进 WAR", e);
        }
    }


    public CourseDao() {
        // 不在构造时连接数据库：连接推迟到每次查询时建立，构造过程不改动数据库内容。
    }

    /**
     * 按学号精确查询实验账号（区分大小写，也不忽略尾部空格）；不验证密码。
     *
     * @param studentId 学号
     * @return 找到时返回账号信息，学号为 null/空串或不存在时返回 null
     */
    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_STUDENT)) {
            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new StudentAccount(
                        resultSet.getString("student_id"),
                        resultSet.getString("student_name"),
                        resultSet.getString("password"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询实验账号失败", e);
        }
    }

    /**
     * 查询全部课程（含满员课程），按课程编号升序排列；无数据时返回空列表，不返回 null。
     */
    public List<Course> findAllCourses() {
        List<Course> courses = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL_COURSES);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                courses.add(new Course(
                        resultSet.getString("course_id"),
                        resultSet.getString("course_name"),
                        resultSet.getString("teacher_name"),
                        resultSet.getInt("credits"),
                        resultSet.getInt("capacity"),
                        resultSet.getInt("remaining")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询课程失败", e);
        }
        return List.copyOf(courses);
    }

    private Connection openConnection() throws SQLException {
        String url = System.getenv(ENV_URL);
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("数据库连接未配置：缺少环境变量 " + ENV_URL);
        }
        String user = System.getenv(ENV_USER);
        String password = System.getenv(ENV_PASSWORD);
        if (user == null || user.isBlank()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, user, password == null ? "" : password);
    }
}
