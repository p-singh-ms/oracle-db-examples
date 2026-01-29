package com.oracle.jdbc.samples.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import oracle.jdbc.OracleDriver;

/**
 * Central place for obtaining JDBC connections so vendors can be switched via config.
 */
public final class ConnectionFactory {

  private static final DatabaseConfig CONFIG = DatabaseConfig.fromEnvironment();
  private static final Object DRIVER_LOCK = new Object();
  private static volatile boolean driverInitialized = false;

  private ConnectionFactory() {
  }

  public static DatabaseConfig getConfig() {
    return CONFIG;
  }

  public static Connection getConnection() throws SQLException {
    ensureDriverInitialized();
    return DriverManager.getConnection(CONFIG.getJdbcUrl(), CONFIG.getUsername(), CONFIG.getPassword());
  }

  private static void ensureDriverInitialized() throws SQLException {
    if (driverInitialized) {
      return;
    }
    synchronized (DRIVER_LOCK) {
      if (driverInitialized) {
        return;
      }
      try {
        switch (CONFIG.getVendor()) {
          case POSTGRES:
            Class.forName("org.postgresql.Driver");
            break;
          case ORACLE:
          default:
            DriverManager.registerDriver(new OracleDriver());
            break;
        }
        driverInitialized = true;
      } catch (ClassNotFoundException ex) {
        throw new SQLException("Unable to load JDBC driver for vendor: " + CONFIG.getVendor(), ex);
      }
    }
  }
}
