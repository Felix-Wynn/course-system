package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.service.CourseService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 可选课程查询接口：GET /api/courses
 * 仅通过会话识别当前登录学生，不接收学号参数，不越层调用 DAO 的查询方法。
 */
@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER = Logger.getLogger(CourseServlet.class.getName());

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            HttpSession session = request.getSession(false);
            Object studentId = session == null ? null : session.getAttribute("studentId");
            if (!(studentId instanceof String id) || id.isBlank()) {
                Json.write(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "UNAUTHORIZED", "请先登录", null);
                return;
            }

            List<Course> courses = service.getAvailableCourses();
            StringBuilder data = new StringBuilder(courses.size() * 160 + 2);
            data.append('[');
            for (int i = 0; i < courses.size(); i++) {
                if (i > 0) {
                    data.append(',');
                }
                data.append(toJson(courses.get(i)));
            }
            data.append(']');

            Json.write(response, HttpServletResponse.SC_OK, "SUCCESS", "查询成功", data.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "查询可选课程发生内部异常", e);
            Json.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "服务器内部错误", null);
        }
    }

    private static String toJson(Course course) {
        return "{\"courseId\":" + Json.quote(course.courseId())
                + ",\"courseName\":" + Json.quote(course.courseName())
                + ",\"teacherName\":" + Json.quote(course.teacherName())
                + ",\"credits\":" + course.credits()
                + ",\"capacity\":" + course.capacity()
                + ",\"remaining\":" + course.remaining() + "}";
    }
}
