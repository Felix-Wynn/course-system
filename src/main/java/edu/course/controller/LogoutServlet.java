package edu.course.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 退出登录接口：POST /api/logout
 * 只销毁当前会话并返回统一结构，不涉及任何业务逻辑与数据访问。
 * 幂等：会话已失效时同样返回成功，前端可直接跳回登录页。
 */
@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER = Logger.getLogger(LogoutServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            Json.write(response, HttpServletResponse.SC_OK, "SUCCESS", "已退出登录", null);
        } catch (IllegalStateException e) {
            // 会话已被销毁，结果与退出登录一致
            Json.write(response, HttpServletResponse.SC_OK, "SUCCESS", "已退出登录", null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "退出登录处理发生内部异常", e);
            Json.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "服务器内部错误", null);
        }
    }
}
