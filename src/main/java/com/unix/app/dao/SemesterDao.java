package com.unix.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SemesterDao {

    public List<String> getAvailableSemesters() {

        List<String> semesters = new ArrayList<>();

        String sql =
                "SELECT semesterID, semester, year " +
                "FROM semester " +
                "WHERE openForEnrolment = 1 " +
                "ORDER BY year DESC, semester DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int semesterId = rs.getInt("semesterID");
                int sem = rs.getInt("semester");
                int year = rs.getInt("year");

                semesters.add(semesterId + "|" + "Semester " + sem + " " + year);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return semesters;
    }
}