package com.unix.app.servlets;

import com.unix.app.dao.StudentDao;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String error = req.getParameter("error");

        out.println("<!DOCTYPE html><html><head><title>UniX Login</title></head><body>");
        out.println("<h1>UniX Login</h1>");

        if (error != null) {
            out.println("<p style='color:red;'>Login failed: invalid username or password</p>");
        }

        out.println("<form method='post' action='" + req.getContextPath() + "/login'>");
        out.println("Student No: <input type='text' name='username'/><br/><br/>");
        out.println("Password: <input type='password' name='password'/><br/><br/>");
        out.println("<button type='submit'>Login</button>");
        out.println("</form>");

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println(">>> POST HIT");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        
        if (username != null) username = username.trim();
        if (password != null) password = password.trim();

        
        System.out.println("[LOGIN] username='" + username + "' passwordLen=" + (password == null ? 0 : password.length()));

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/login?error=1");
            return;
        }

        StudentDao dao = new StudentDao();
        boolean ok = dao.validateLogin(username, password);

        System.out.println("[LOGIN] result=" + ok);

        if (ok) {
            req.getSession(true).setAttribute("username", username);

            
            resp.sendRedirect(req.getContextPath() + "/semester");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login?error=1");
        }
    }
}