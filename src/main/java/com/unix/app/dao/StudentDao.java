package com.unix.app.dao;

import com.unix.app.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentDao {

    public boolean validateLogin(String stdNo, String passwordPlain) {

        String sql = "SELECT password FROM student WHERE stdNo = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, stdNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;

                String storedHash = rs.getString("password");
                String inputHash = PasswordUtil.sha256(passwordPlain);

                return inputHash.equalsIgnoreCase(storedHash);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}