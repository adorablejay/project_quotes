package com.example;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/user")
public class UserServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String email = (session != null) ? (String) session.getAttribute("userEmail") : null;
        resp.setContentType("application/json; charset=UTF-8");
        if (email != null) {
            resp.getWriter().write("{\"email\": \"" + email + "\"}");
        } else {
            resp.getWriter().write("{}");
        }
    }
}