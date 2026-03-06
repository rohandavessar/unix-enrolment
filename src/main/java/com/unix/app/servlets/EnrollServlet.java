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
            resp.sendRedirect("login");
            return;
        }

        String semesterLabel = (String) session.getAttribute("semesterLabel");
        Integer semesterId = (Integer) session.getAttribute("semesterId");

        if (semesterLabel == null) semesterLabel = "Unknown Semester";

        CourseDao dao = new CourseDao();
        List<Course> courses = dao.getCoursesForSemester(semesterId);

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        out.println("<html><head><title>Course Enrolment</title></head><body>");
        out.println("<h1>Course Enrolment</h1>");
        out.println("<p><b>Semester:</b> " + semesterLabel + "</p>");

        if (courses == null || courses.isEmpty()) {
            out.println("<p style='color:red;'>No courses available for this semester.</p>");
            out.println("<a href='semester'>Back</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<form method='post' action='enroll'>");

        for (Course c : courses) {
            out.println("<input type='checkbox' name='course' value='" + c.getCode() + "'/>");
            out.println(c.getCode() + " - " + c.getName() + " (" + c.getType() + " credits)<br/>");
        }

        out.println("<br/><button type='submit'>Enrol</button>");
        out.println("</form>");

        out.println("<br/><a href='semester'>Back</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect("login");
            return;
        }

        String username = (String) session.getAttribute("username");
        String semesterLabel = (String) session.getAttribute("semesterLabel");
        Integer semesterId = (Integer) session.getAttribute("semesterId");

        String[] selected = req.getParameterValues("course");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        out.println("<html><head><title>Enrolment Confirmation</title></head><body>");
        out.println("<h1>Enrolment Confirmation</h1>");
        out.println("<p><b>Student:</b> " + username + "</p>");
        out.println("<p><b>Semester:</b> " + semesterLabel + "</p>");

        if (selected == null || selected.length == 0) {
            out.println("<p style='color:red;'>No courses selected.</p>");
            out.println("<a href='enroll'>Back</a>");
            out.println("</body></html>");
            return;
        }

        CourseDao dao = new CourseDao();

        // Business Rule 1: Max 40 credits
        int totalCredits = dao.getTotalCredits(selected);
        if (totalCredits > 40) {
            out.println("<p style='color:red;'>Error: A student cannot enrol in more than 40 units per semester.</p>");
            out.println("<a href='enroll'>Back</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<p><b>Selected Courses:</b></p>");
        out.println("<ul>");

        for (String c : selected) {

            // Business Rule 2: Capacity check
            if (!dao.hasCapacity(semesterId, c)) {
                out.println("<li>" + c + " - <span style='color:red;'>Error: course is already full</span></li>");
                continue;
            }

            // Business Rule 3: prerequisite placeholder
            out.println("<li>" + c + " - <span style='color:blue;'>Prerequisite check to be completed</span></li>");

            // Business Rule 4: assumed knowledge warning placeholder
            out.println("<li><span style='color:orange;'>Warning: assumed knowledge may not have been completed for " + c + "</span></li>");
        }

        out.println("</ul>");
        out.println("<br/><a href='semester'>Back to semester</a>");
        out.println("</body></html>");
    }
}