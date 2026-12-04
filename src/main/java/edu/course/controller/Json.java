package edu.course.controller;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 控制层内部辅助类：不使用任何 JSON 库，按实验固定结构手工序列化并写出响应。
 */
final class Json {

    private Json() {
    }

    /** 把字符串转成合法的 JSON 字符串字面量（含双引号）。 */
    static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || c == 0x7f || c == '\u2028' || c == '\u2029') {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    /**
     * 写出统一的 JSON 响应：{@code {"code":..,"message":..,"data":..}}，并设置 UTF-8 与 no-store。
     *
     * @param dataJson 已序列化好的 data 片段，null 表示 data:null
     */
    static void write(HttpServletResponse response, int status, String code, String message, String dataJson)
            throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.resetBuffer();
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        String body = "{\"code\":" + quote(code)
                + ",\"message\":" + quote(message)
                + ",\"data\":" + (dataJson == null ? "null" : dataJson)
                + "}";
        response.getWriter().write(body);
        response.getWriter().flush();
    }
}
