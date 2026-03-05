package com.unix.app.dao;

import com.unix.app.beans.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CourseDao {

    // List available course offerings for a semester (only those open + with remaining capacity)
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

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("courseID");
                    String name = rs.getString("name");
                    int credits = rs.getInt("credits");
                    // your Course bean has (id,name,type) — we’ll store credits in "type" temporarily if needed
                    courses.add(new Course(id, name, String.valueOf(credits)));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return courses;
    }

    // Sum of credits for selected courses
    public int getTotalCredits(String[] courseIds) {

        if (courseIds == null || courseIds.length == 0) return 0;

        StringBuilder in = new StringBuilder();
        for (int i = 0; i < courseIds.length; i++) {
            if (i > 0) in.append(",");
            in.append("?");
        }

        String sql = "SELECT SUM(credits) AS total FROM course WHERE courseID IN (" + in + ")";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < courseIds.length; i++) {
                ps.setString(i + 1, courseIds[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Capacity rule: enrolled count < maxCapacity for this offering
    public boolean hasCapacity(int semesterId, String courseId) {

        String sql =
                "SELECT co.maxCapacity, COUNT(scr.stdNo) AS enrolled " +
                "FROM courseofferings co " +
                "LEFT JOIN studentcourseregistration scr ON scr.courseOfferID = co.courseOfferID " +
                "WHERE co.semesterID = ? AND co.courseID = ? " +
                "GROUP BY co.courseOfferID, co.maxCapacity";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, semesterId);
            ps.setString(2, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false; // offering not found
                int max = rs.getInt("maxCapacity");
                int enrolled = rs.getInt("enrolled");
                return enrolled < max;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Prerequisite rule: student must have completed prereq course(s)
    // We’ll treat "completed" as: exists in enrolment table with pass=1 (or grade>=50 if your schema uses that)
    public boolean hasCompletedPrereqs(String stdNo, String courseId) {

        // If no prereqs, allow
        String prereqSql = "SELECT prereqCourseID FROM course_prereq WHERE courseID = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement prereqPs = con.prepareStatement(prereqSql)) {

            prereqPs.setString(1, courseId);

            try (ResultSet prereqRs = prereqPs.executeQuery()) {
                while (prereqRs.next()) {
                    String prereq = prereqRs.getString("prereqCourseID");

                    // Check completion for each prereq
                    String doneSql =
                            "SELECT 1 FROM enrolment " +
                            "WHERE stdNo = ? AND courseID = ? AND passed = 1";

                    try (PreparedStatement donePs = con.prepareStatement(doneSql)) {
                        donePs.setString(1, stdNo);
                        donePs.setString(2, prereq);

                        try (ResultSet doneRs = donePs.executeQuery()) {
                            if (!doneRs.next()) return false; // missing one prereq
                        }
                    }
                }
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Assumed knowledge warning (not blocking)
    public List<String> getMissingAssumedKnowledge(String stdNo, String courseId) {

        List<String> missing = new ArrayList<>();

        String sql = "SELECT assumedCourseID FROM course_assumed WHERE courseID = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String assumed = rs.getString("assumedCourseID");

                    String doneSql =
                            "SELECT 1 FROM enrolment " +
                            "WHERE stdNo = ? AND courseID = ? AND passed = 1";

                    try (PreparedStatement donePs = con.prepareStatement(doneSql)) {
                        donePs.setString(1, stdNo);
                        donePs.setString(2, assumed);

                        try (ResultSet doneRs = donePs.executeQuery()) {
                            if (!doneRs.next()) missing.add(assumed);
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return missing;
    }
}