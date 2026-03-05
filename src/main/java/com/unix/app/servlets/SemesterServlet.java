package com.unix.app.servlets;

import com.unix.app.dao.SemesterDao;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class SemesterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect("/login");
            return;
        }

        SemesterDao dao = new SemesterDao();
        List<String> semesters = dao.getAvailableSemesters();

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        out.println("<html>");
        out.println("<head><title>Select Semester</title></head>");
        out.println("<body>");

        out.println("<h1>Select Semester</h1>");

        out.println("<form method='post'>");
        out.println("<select name='semester'>");

        for (String s : semesters) {
            out.println("<option value='" + s + "'>" + s.split("\\|")[1] + "</option>");
        }

        out.println("</select>");
        out.println("<br/><br/>");

        out.println("<button type='submit'>Continue</button>");
        out.println("</form>");

        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession();

        String semesterValue = req.getParameter("semester");

        // semesterValue format: "semesterID|Semester X YEAR"
        String[] parts = semesterValue.split("\\|");

        int semesterId = Integer.parseInt(parts[0]);
        String semesterLabel = parts[1];

        session.setAttribute("semesterId", semesterId);
        session.setAttribute("semesterLabel", semesterLabel);

        resp.sendRedirect("/enroll");
    }
}