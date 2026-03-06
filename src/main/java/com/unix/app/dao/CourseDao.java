package com.unix.app.dao;

import com.unix.app.beans.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CourseDao {

    public List<Course> getCoursesForSemester(int semesterId) {

        List<Course> courses = new ArrayList<>();

        String sql =
                "SELECT c.courseID, c.name, c.credits " +
                "FROM courseofferings co " +
                "JOIN course c ON co.courseID = c.courseID " +
                "WHERE co.semesterID = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, semesterId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String id = rs.getString("courseID");
                String name = rs.getString("name");
                int credits = rs.getInt("credits");

                courses.add(new Course(id, name, String.valueOf(credits)));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return courses;
    }

    public int getTotalCredits(String[] courseIds) {

        if (courseIds == null || courseIds.length == 0) {
            return 0;
        }

        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < courseIds.length; i++) {
            placeholders.append("?");
            if (i < courseIds.length - 1) {
                placeholders.append(",");
            }
        }

        String sql = "SELECT SUM(credits) AS totalCredits FROM course WHERE courseID IN (" + placeholders + ")";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < courseIds.length; i++) {
                ps.setString(i + 1, courseIds[i]);
            }

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("totalCredits");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public boolean hasCapacity(int semesterId, String courseId) {

        String sql =
                "SELECT co.maxCapacity, COUNT(e.enrolmentID) AS currentCount " +
                "FROM courseofferings co " +
                "LEFT JOIN enrolment e ON co.courseOfferID = e.offeringID " +
                "WHERE co.semesterID = ? AND co.courseID = ? " +
                "GROUP BY co.courseOfferID, co.maxCapacity";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, semesterId);
            ps.setString(2, courseId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int maxCapacity = rs.getInt("maxCapacity");
                int currentCount = rs.getInt("currentCount");
                return currentCount < maxCapacity;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}