package com.example;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        String jdbcURL = "jdbc:mariadb://10.250.2.20:3306/quote_db"; // 예: 10.250.1.100
        String dbUser = "root";
        String dbPass = "qwe123";

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass)) {
            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // 로그인 성공: 세션에 사용자 저장
                HttpSession session = req.getSession();
                session.setAttribute("userEmail", email);

                resp.sendRedirect("index.html"); // 성공 시 메인으로
            } else {
                // 실패
                resp.sendRedirect("login.html?error=1");
            }

        } catch (SQLException e) {
            throw new ServletException("DB 오류", e);
        }
    }
}
