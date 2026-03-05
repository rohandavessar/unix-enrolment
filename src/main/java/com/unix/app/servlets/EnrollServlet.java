package com.unix.app.servlets;

import com.unix.app.beans.Course;
import com.unix.app.dao.CourseDao;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class EnrollServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect("/login");
            return;
        }

        Integer semesterId = (Integer) session.getAttribute("semesterId");
        String semesterLabel = (String) session.getAttribute("semesterLabel");
        if (semesterId == null) {
            resp.sendRedirect("/semester");
            return;
        }
        if (semesterLabel == null) semesterLabel = "Unknown Semester";

        CourseDao dao = new CourseDao();
        List<Course> courses = dao.getCoursesForSemester(semesterId);

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<html><body>");
        out.println("<h1>Course Enrolment</h1>");
        out.println("<p><b>Semester:</b> " + semesterLabel + "</p>");

        if (courses.isEmpty()) {
            out.println("<p style='color:red;'>No course offerings found for this semester.</p>");
            out.println("<a href='/semester'>Back</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<form method='post' action='/enroll'>");

        for (Course c : courses) {
            out.println("<label>");
            out.println("<input type='checkbox' name='course' value='" + c.getCode() + "'/> ");
            out.println(c.getCode() + " - " + c.getName());
            out.println("</label><br/>");
        }

        out.println("<br/><button type='submit'>Enrol</button>");
        out.println("</form>");

        out.println("<br/><a href='/semester'>Back</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect("/login");
            return;
        }

        String username = (String) session.getAttribute("username");
        Integer semesterId = (Integer) session.getAttribute("semesterId");
        String semesterLabel = (String) session.getAttribute("semesterLabel");
        if (semesterLabel == null) semesterLabel = "Unknown Semester";

        String[] selected = req.getParameterValues("course");

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<html><body>");
        out.println("<h1>Enrolment Result</h1>");
        out.println("<p><b>Student:</b> " + username + "</p>");
        out.println("<p><b>Semester:</b> " + semesterLabel + "</p>");

        if (selected == null || selected.length == 0) {
            out.println("<p style='color:red;'>No courses selected.</p>");
            out.println("<a href='/enroll'>Back</a>");
            out.println("</body></html>");
            return;
        }

        CourseDao dao = new CourseDao();

        // Sprint 4 rule: max 40 credits
        int totalCredits = dao.getTotalCredits(selected);
        if (totalCredits > 40) {
            out.println("<p style='color:red;'>Error: Maximum 40 credits allowed per semester.</p>");
            out.println("<a href='/enroll'>Back</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<h3>Selected Courses</h3><ul>");

        for (String courseId : selected) {

            // Sprint 4 rule: capacity
            if (semesterId != null && !dao.hasCapacity(semesterId, courseId)) {
                out.println("<li>" + courseId + " - <span style='color:red;'>FULL</span></li>");
                continue;
            }

            // Sprint 4 placeholders (you can implement properly later)
            out.println("<li>" + courseId +
                    " - <span style='color:orange;'>Warning: assumed knowledge not verified</span></li>");
        }

        out.println("</ul>");
        out.println("<br/><a href='/semester'>Back to semester</a>");
        out.println("</body></html>");
    }
}