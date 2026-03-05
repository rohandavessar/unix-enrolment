package com.unix.app.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class Db {

    public static Connection getConnection() {

        try {

            Properties props = new Properties();
            InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties");
            props.load(in);

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String pass = props.getProperty("db.password");

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(url, user, pass);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}