package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 业务逻辑层：验证学生身份、筛选可选课程。
 * 不引用 Servlet/HTTP/Session 对象，不维护会话，不直接访问数据库。
 */
public class CourseService {

    private final CourseDao dao;

    public CourseService(CourseDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("CourseDao 不能为 null");
        }
        this.dao = dao;
    }

    /**
     * 校验学号与密码。学号、密码均按原始字符串完整比较（不转大小写、不去空格）。
     *
     * @return 验证通过返回新的 Student（不含密码），否则返回 null
     */
    public Student login(String studentId, String password) {
        if (isBlank(studentId) || isBlank(password)) {
            return null;
        }
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null) {
            return null;
        }
        String storedPassword = account.password();
        if (storedPassword == null || !storedPassword.equals(password)) {
            return null;
        }
        return new Student(account.studentId(), account.studentName());
    }

    /**
     * 返回剩余名额大于 0 的课程，保持课程编号升序；无符合条件课程时返回空列表。
     */
    public List<Course> getAvailableCourses() {
        List<Course> all = dao.findAllCourses();
        List<Course> available = new ArrayList<>();
        for (Course course : all) {
            if (course.remaining() > 0) {
                available.add(course);
            }
        }
        available.sort(Comparator.comparing(Course::courseId));
        return List.copyOf(available);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
