package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 登录接口：POST /api/login
 * 只负责 HTTP 参数解析、会话管理与响应封装，业务判断全部交给 CourseService。
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    private static final int SESSION_TIMEOUT_SECONDS = 1800;

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding("UTF-8");

            // 登录参数不允许放在 URL 查询字符串中
            if (request.getQueryString() != null) {
                rejectInvalidParameter(request, response);
                return;
            }
            String contentType = request.getContentType();
            if (contentType == null
                    || !contentType.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")) {
                rejectInvalidParameter(request, response);
                return;
            }

            Map<String, String[]> parameters = request.getParameterMap();
            String[] studentIds = parameters.get("studentId");
            String[] passwords = parameters.get("password");
            // 参数缺失、重复（数组长度不为 1）均视为无效参数
            if (studentIds == null || studentIds.length != 1 || passwords == null || passwords.length != 1) {
                rejectInvalidParameter(request, response);
                return;
            }

            String studentId = studentIds[0];
            String password = passwords[0];
            if (isBlank(studentId) || isBlank(password)) {
                rejectInvalidParameter(request, response);
                return;
            }

            Student student = service.login(studentId, password);
            if (student == null) {
                invalidateSession(request);
                Json.write(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "INVALID_CREDENTIALS", "学号或密码错误", null);
                return;
            }

            invalidateSession(request);
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
            session.setAttribute("studentId", student.studentId());

            String data = "{\"studentId\":" + Json.quote(student.studentId())
                    + ",\"studentName\":" + Json.quote(student.studentName()) + "}";
            Json.write(response, HttpServletResponse.SC_OK, "SUCCESS", "登录成功", data);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "登录处理发生内部异常", e);
            invalidateSession(request);
            Json.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "服务器内部错误", null);
        }
    }

    private void rejectInvalidParameter(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        invalidateSession(request);
        Json.write(response, HttpServletResponse.SC_BAD_REQUEST,
                "INVALID_PARAMETER", "学号和密码参数无效", null);
    }

    private void invalidateSession(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        } catch (IllegalStateException ignored) {
            // 会话已失效，无需处理
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
