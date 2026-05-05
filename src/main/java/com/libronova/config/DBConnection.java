package com.libronova.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private final AppConfig appConfig;

    public DBConnection(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                appConfig.get("db.url"),
                appConfig.get("db.user"),
                appConfig.get("db.password")
        );
    }
}
