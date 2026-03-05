package com.unix.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.unix.app.util.PasswordUtil;

public class StudentDao {

    public boolean validateLogin(String stdNo, String password) {

        if (stdNo == null || password == null) return false;

        stdNo = stdNo.trim();
        password = password.trim();

        String sql = "SELECT password FROM student WHERE stdNo = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, stdNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) return false;

                String storedHash = rs.getString("password");
                String inputHash = PasswordUtil.hash(password);

                // TEMP DEBUG (remove later)
                System.out.println("[LOGIN-DEBUG] stored=" + storedHash);
                System.out.println("[LOGIN-DEBUG] input =" + inputHash);

                return storedHash != null && storedHash.equals(inputHash);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}