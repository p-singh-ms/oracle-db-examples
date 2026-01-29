package com.oracle.jdbc.samples.config;

import java.util.Locale;
import java.util.Objects;

/**
 * Simple holder for runtime database configuration so we can switch vendors via env vars.
 */
public final class DatabaseConfig {

  public enum Vendor {
    ORACLE,
    POSTGRES;

    public static Vendor from(String value) {
      if (value == null) {
        return ORACLE;
      }
      String normalized = value.trim().toLowerCase(Locale.ROOT);
      if ("postgres".equals(normalized) || "postgresql".equals(normalized)) {
        return POSTGRES;
      }
      return ORACLE;
    }
  }

  private final Vendor vendor;
  private final String jdbcUrl;
  private final String username;
  private final String password;

  private DatabaseConfig(Vendor vendor, String jdbcUrl, String username, String password) {
    this.vendor = Objects.requireNonNull(vendor, "vendor");
    this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "jdbcUrl");
    this.username = Objects.requireNonNull(username, "username");
    this.password = Objects.requireNonNull(password, "password");
  }

  public static DatabaseConfig fromEnvironment() {
    Vendor vendor = Vendor.from(getEnv("DB_VENDOR", "oracle"));
    String url = getEnv("JDBC_URL", "jdbc:oracle:thin:@//13.84.169.179:1521/orcl");
    String user = getEnv("DB_USER", "HR");
    String password = getEnv("DB_PASSWORD", "EarlGreyTea$");
    return new DatabaseConfig(vendor, url, user, password);
  }

  private static String getEnv(String key, String defaultValue) {
    String value = System.getenv(key);
    if (value == null || value.trim().isEmpty()) {
      value = System.getProperty(key);
    }
    if (value == null || value.trim().isEmpty()) {
      return defaultValue;
    }
    return value.trim();
  }

  public Vendor getVendor() {
    return vendor;
  }

  public String getJdbcUrl() {
    return jdbcUrl;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }
}
