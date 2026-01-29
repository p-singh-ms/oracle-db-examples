package com.oracle.jdbc.samples.bean;

import com.oracle.jdbc.samples.config.ConnectionFactory;
import com.oracle.jdbc.samples.config.DatabaseConfig;
import com.oracle.jdbc.samples.entity.Employee;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import oracle.jdbc.OracleTypes;

/**
 * JdbcBean implementation that now supports Oracle and Postgres via env-driven config.
 */
public class JdbcBeanImpl implements JdbcBean {

  private static final Logger logger = Logger.getLogger("com.oracle.jdbc.samples.bean.JdbcBeanImpl");

  private static final String EMPLOYEE_SELECT =
      "SELECT Employee_Id, First_Name, Last_Name, Email, Phone_Number, Job_Id, Salary FROM EMPLOYEES";

  private static final String TOTAL_SALARY_SQL = "SELECT COALESCE(SUM(SALARY), 0) FROM EMPLOYEES";
  private static final String MIN_SALARY_SQL = "SELECT COALESCE(MIN(SALARY), 0) FROM EMPLOYEES";
  private static final String MAX_SALARY_SQL = "SELECT COALESCE(MAX(SALARY), 0) FROM EMPLOYEES";
  private static final String TIER3_COUNT_SQL =
      "SELECT COUNT(EMPLOYEE_ID) FROM EMPLOYEES WHERE SALARY >= ? AND SALARY < 7000";
  private static final String TIER2_COUNT_SQL =
      "SELECT COUNT(EMPLOYEE_ID) FROM EMPLOYEES WHERE SALARY > 7001 AND SALARY < 15000";
  private static final String TIER1_COUNT_SQL =
      "SELECT COUNT(EMPLOYEE_ID) FROM EMPLOYEES WHERE SALARY > 15001 AND SALARY < ?";
  private static final String TIER3_UPDATE_SQL =
      "UPDATE EMPLOYEES SET SALARY = (SALARY + ?) WHERE SALARY > ? AND SALARY < 7000";
  private static final String TIER2_UPDATE_SQL =
      "UPDATE EMPLOYEES SET SALARY = (SALARY + ?) WHERE SALARY > 7001 AND SALARY < 15000";
  private static final String TIER1_UPDATE_SQL =
      "UPDATE EMPLOYEES SET SALARY = (SALARY + ?) WHERE SALARY > 15001 AND SALARY < ?";

  private final DatabaseConfig databaseConfig;

  public JdbcBeanImpl() {
    this(ConnectionFactory.getConfig());
  }

  JdbcBeanImpl(DatabaseConfig config) {
    this.databaseConfig = config;
  }

  @Override
  public List<Employee> getEmployees() {
    List<Employee> returnValue = new ArrayList<>();
    try (Connection connection = ConnectionFactory.getConnection();
         Statement statement = connection.createStatement();
         ResultSet resultSet = statement.executeQuery(EMPLOYEE_SELECT)) {
      mapEmployees(resultSet, returnValue);
    } catch (SQLException ex) {
      logger.log(Level.SEVERE, "Error fetching employees", ex);
    }

    return returnValue;
  }

  @Override
  public List<Employee> getEmployee(int empId) {
    List<Employee> returnValue = new ArrayList<>();

    try (Connection connection = ConnectionFactory.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(
             EMPLOYEE_SELECT + " WHERE Employee_Id = ?")) {
      preparedStatement.setInt(1, empId);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          returnValue.add(new Employee(resultSet));
        }
      }
    } catch (SQLException ex) {
      logger.log(Level.SEVERE, "Error fetching employee by id", ex);
    }

    return returnValue;
  }

  @Override
  public Employee updateEmployee(int empId) {
    throw new UnsupportedOperationException("Not supported yet.");
  }

  @Override
  public List<Employee> getEmployeeByFn(String fn) {
    List<Employee> returnValue = new ArrayList<>();

    try (Connection connection = ConnectionFactory.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(
             EMPLOYEE_SELECT + " WHERE First_Name LIKE ?")) {
      preparedStatement.setString(1, fn + '%');
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        mapEmployees(resultSet, returnValue);
      }
    } catch (SQLException ex) {
      logger.log(Level.SEVERE, "Error fetching employees by first name", ex);
    }

    return returnValue;
  }

  @Override
  public List<Employee> incrementSalary(int incrementPct) {
    if (databaseConfig.getVendor() == DatabaseConfig.Vendor.ORACLE) {
      List<Employee> fromOracle = callOracleIncrementSalary(incrementPct);
      if (!fromOracle.isEmpty()) {
        return fromOracle;
      }
      logger.info("Oracle stored procedure path returned no data; falling back to SQL implementation");
    }

    return incrementSalaryWithSql(incrementPct);
  }

  private List<Employee> callOracleIncrementSalary(int incrementPct) {
    List<Employee> returnValue = new ArrayList<>();
    try (Connection connection = ConnectionFactory.getConnection();
         CallableStatement callableStatement = connection.prepareCall("begin ? :=  refcur_pkg.incrementsalary(?); end;")) {
      callableStatement.registerOutParameter(1, OracleTypes.CURSOR);
      callableStatement.setInt(2, incrementPct);
      callableStatement.execute();
      try (ResultSet resultSet = (ResultSet) callableStatement.getObject(1)) {
        mapEmployees(resultSet, returnValue);
      }
    } catch (SQLException ex) {
      logger.log(Level.SEVERE, "Error invoking Oracle salary increment stored procedure", ex);
    }

    return returnValue;
  }

  private List<Employee> incrementSalaryWithSql(int incrementPct) {
    List<Employee> employees = new ArrayList<>();
    if (incrementPct <= 0) {
      throw new IllegalArgumentException("Invalid percentage provided: " + incrementPct);
    }

    try (Connection connection = ConnectionFactory.getConnection()) {
      boolean originalAutoCommit = connection.getAutoCommit();
      try {
        connection.setAutoCommit(false);

        double totalSalary = selectDouble(connection, TOTAL_SALARY_SQL);
        double minSalary = selectDouble(connection, MIN_SALARY_SQL);
        double maxSalary = selectDouble(connection, MAX_SALARY_SQL);

        double totalBudget = (totalSalary * incrementPct) / 100d;
        double tier3Hike = computeTierHike(totalBudget * 0.60d,
            selectInt(connection, TIER3_COUNT_SQL, minSalary));
        double tier2Hike = computeTierHike(totalBudget * 0.30d,
            selectInt(connection, TIER2_COUNT_SQL));
        double tier1Hike = computeTierHike(totalBudget * 0.10d,
            selectInt(connection, TIER1_COUNT_SQL, maxSalary));

        if (tier3Hike > 0d) {
          executeUpdate(connection, TIER3_UPDATE_SQL, tier3Hike, minSalary);
        }
        if (tier2Hike > 0d) {
          executeUpdate(connection, TIER2_UPDATE_SQL, tier2Hike);
        }
        if (tier1Hike > 0d) {
          executeUpdate(connection, TIER1_UPDATE_SQL, tier1Hike, maxSalary);
        }

        connection.commit();
      } catch (SQLException ex) {
        connection.rollback();
        throw ex;
      } finally {
        connection.setAutoCommit(originalAutoCommit);
      }

      try (PreparedStatement preparedStatement = connection.prepareStatement(EMPLOYEE_SELECT);
           ResultSet resultSet = preparedStatement.executeQuery()) {
        mapEmployees(resultSet, employees);
      }
    } catch (SQLException ex) {
      logger.log(Level.SEVERE, "Error incrementing salary using SQL logic", ex);
    }

    return employees;
  }

  private void mapEmployees(ResultSet resultSet, List<Employee> target) throws SQLException {
    while (resultSet.next()) {
      target.add(new Employee(resultSet));
    }
  }

  private double selectDouble(Connection connection, String sql, Object... params) throws SQLException {
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      bindParameters(preparedStatement, params);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          double value = resultSet.getDouble(1);
          if (resultSet.wasNull()) {
            return 0d;
          }
          return value;
        }
      }
    }
    return 0d;
  }

  private int selectInt(Connection connection, String sql, Object... params) throws SQLException {
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      bindParameters(preparedStatement, params);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          return resultSet.getInt(1);
        }
      }
    }
    return 0;
  }

  private void executeUpdate(Connection connection, String sql, Object... params) throws SQLException {
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      bindParameters(preparedStatement, params);
      preparedStatement.executeUpdate();
    }
  }

  private void bindParameters(PreparedStatement preparedStatement, Object... params) throws SQLException {
    if (params == null) {
      return;
    }
    for (int i = 0; i < params.length; i++) {
      preparedStatement.setObject(i + 1, params[i]);
    }
  }

  private double computeTierHike(double tierBudget, int employeeCount) {
    if (employeeCount <= 0 || tierBudget <= 0d) {
      return 0d;
    }
    return Math.ceil(tierBudget / employeeCount);
  }
}
