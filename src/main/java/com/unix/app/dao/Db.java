package com.unix.app.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.util.Properties;

public class Db {

    private static HikariDataSource ds;

    static {
        try {
            Properties props = new Properties();

            // load db.properties from classpath (src/main/resources)
            try (InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in == null) throw new RuntimeException("db.properties not found in src/main/resources");
                props.load(in);
            }

            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(props.getProperty("db.url"));
            cfg.setUsername(props.getProperty("db.user"));
            cfg.setPassword(props.getProperty("db.password"));

            // pool tuning (safe defaults)
            cfg.setMaximumPoolSize(10);
            cfg.setMinimumIdle(2);
            cfg.setPoolName("UniXPool");

            // MySQL driver (usually auto, but safe)
            cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");

            ds = new HikariDataSource(cfg);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to init DB pool", e);
        }
    }

    public static Connection getConnection() throws Exception {
        return ds.getConnection();
    }
}