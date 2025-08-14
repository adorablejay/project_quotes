package com.example;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/favorite")
public class FavoriteServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        // 요청 인코딩 설정
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        
        HttpSession session = req.getSession(false);
        String email = (session != null) ? (String) session.getAttribute("userEmail") : null;

        if (email == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String quote = req.getParameter("quote");
        String author = req.getParameter("author");

        String jdbcURL = "jdbc:mariadb://10.250.2.20:3306/quote_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
        String dbUser = "root";
        String dbPass = "qwe123";

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass)) {
            if (quote != null && author != null) {
                // 특정 명언의 찜 상태 확인
                String sql = "SELECT COUNT(*) FROM favorites WHERE email = ? AND quote = ? AND author = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                stmt.setString(2, quote);
                stmt.setString(3, author);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    int count = rs.getInt(1);
                    resp.setContentType("application/json; charset=UTF-8");
                    resp.getWriter().write("{\"isFavorite\": " + (count > 0) + "}");
                }
            } else {
                // 전체 찜리스트 가져오기
                String sql = "SELECT quote, author FROM favorites WHERE email = ? ORDER BY id DESC";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                ResultSet rs = stmt.executeQuery();
                
                resp.setContentType("application/json; charset=UTF-8");
                StringBuilder jsonBuilder = new StringBuilder();
                jsonBuilder.append("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) jsonBuilder.append(",");
                    String quoteText = rs.getString("quote");
                    String authorText = rs.getString("author");
                    
                    // JSON 이스케이프 처리 (더 안전한 방법)
                    quoteText = escapeJsonString(quoteText);
                    authorText = escapeJsonString(authorText);
                    
                    jsonBuilder.append("{\"quote\":\"").append(quoteText).append("\",\"author\":\"").append(authorText).append("\"}");
                    first = false;
                }
                jsonBuilder.append("]");
                resp.getWriter().write(jsonBuilder.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write("{\"error\": \"Database error: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write("{\"error\": \"Server error: " + e.getMessage() + "\"}");
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        // 요청과 응답 인코딩 설정 (한글 깨짐 방지)
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        
        HttpSession session = req.getSession(false);
        String email = (session != null) ? (String) session.getAttribute("userEmail") : null;

        if (email == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        BufferedReader reader = req.getReader();
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String body = sb.toString();

        // JSON 파싱 개선
        String quote = null;
        String author = null;
        
        try {
            // 간단한 JSON 파싱 (더 안전한 방법)
            if (body.contains("\"quote\":\"")) {
                int quoteStart = body.indexOf("\"quote\":\"") + 9;
                int quoteEnd = body.indexOf("\"", quoteStart);
                if (quoteEnd > quoteStart) {
                    quote = body.substring(quoteStart, quoteEnd);
                }
            }
            
            if (body.contains("\"author\":\"")) {
                int authorStart = body.indexOf("\"author\":\"") + 10;
                int authorEnd = body.indexOf("\"", authorStart);
                if (authorEnd > authorStart) {
                    author = body.substring(authorStart, authorEnd);
                }
            }
            
            if (quote == null || author == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String jdbcURL = "jdbc:mariadb://10.250.2.20:3306/quote_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
        String dbUser = "root";
        String dbPass = "qwe123";

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass)) {
            String sql = "INSERT INTO favorites (email, quote, author) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, quote);
            stmt.setString(3, author);
            stmt.executeUpdate();
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        String email = (session != null) ? (String) session.getAttribute("userEmail") : null;

        if (email == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String quote = req.getParameter("quote");
        String author = req.getParameter("author");
        if (quote == null || author == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String jdbcURL = "jdbc:mariadb://10.250.2.20:3306/quote_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
        String dbUser = "root";
        String dbPass = "qwe123";

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass)) {
            String sql = "DELETE FROM favorites WHERE email = ? AND quote = ? AND author = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, quote);
            stmt.setString(3, author);
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    // JSON 문자열 이스케이프 처리 메서드
    private String escapeJsonString(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\b", "\\b")
                   .replace("\f", "\\f")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}