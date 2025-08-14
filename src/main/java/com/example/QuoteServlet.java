package com.example;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class QuoteServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String jdbcURL = "jdbc:mariadb://10.250.2.20:3306/quote_db";
        String dbUser = "root";
        String dbPassword = "qwe123";  

        try {
            Class.forName("org.mariadb.jdbc.Driver");
            Connection connection = DriverManager.getConnection(jdbcURL, dbUser, dbPassword);

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM quotes ORDER BY RAND() LIMIT 1");

            if (resultSet.next()) {
                String quote = resultSet.getString("text");
                String author = resultSet.getString("author");

                response.setContentType("application/json; charset=UTF-8");
                response.getWriter().write("{\"quote\": \"" + quote + "\", \"author\": \"" + author + "\"}");
            }

            resultSet.close();
            statement.close();
            connection.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
