package classes.jobs;

import classes.Ui;

import java.sql.*;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Set;

public interface SqlStatements {
  // Create, read, update, delete.
  //int getDatabaseId(Connection conn);
  Hashtable<String, Integer> query_cache = new Hashtable<>();
  Set<String> inserts = new HashSet<>();

  static int cacheSize() {
    return query_cache.size();
  }

  static int cacheAndQuery(Connection conn, String statement) {
    int _theId = 0;
    if (statement.isEmpty()) throw new RuntimeException("No Statement given");
    if (query_cache.containsKey(statement)) {
      return query_cache.get(statement);
    }
    try {
      Statement s = conn.createStatement();
      s.execute(statement);
      ResultSet rs = s.getResultSet();
      if (rs.next()) {
        _theId = rs.getInt(1);
        query_cache.put(statement, _theId);
        return _theId;
      }
    } catch (SQLException e) {
      Ui.println("SQL Exception in " + statement);
      e.printStackTrace();
      System.exit(1);
    }


    return _theId;
  }

  static String QueryBuilder(Connection conn, SqlEnums command,
                             String tableName,
                             String[] columns, String[] column_data) {
    StringBuilder query = new StringBuilder();

    switch (command) {
      case SELECT:
        query.append("SELECT id FROM " + tableName + " WHERE ");
        for (int i = 0; i < columns.length; i++) {
          if (i == columns.length - 1) {
            query.append(columns[i] + " = ?");
            break;
          }
          query.append(columns[i] + " = ? AND ");
        }
        break;
      case SELECT_ALL:
        query.append("SELECT * FROM " + tableName + " WHERE ");
        for (int i = 0; i < columns.length; i++) {
          if (i == columns.length - 1) {
            query.append(columns[i] + " = ?");
            break;
          }
          query.append(columns[i] + " = ? AND ");
        }
        query.append(" LIMIT 1");
        break;

      case INSERT:
        query.append("INSERT INTO " + tableName + "(");
        for (int i = 0; i < columns.length; i++) {
          if (i == columns.length - 1) {
            query.append(columns[i]);
            break;
          }
          query.append(columns[i] + ", ");
        }
        query.append(") ");
        query.append("VALUES (");
        for (int i = 0; i < columns.length; i++) {
          if (i == columns.length - 1) {
            query.append("?");
            break;
          }
          query.append("?, ");
        }
        query.append(") RETURNING id;");
        break;
    }
    try {
      PreparedStatement ps = conn.prepareStatement(query.toString());
      for (int i = 0; i < columns.length; i++) {
        ps.setString(i + 1, column_data[i]);
      }
      return ps.toString();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }

  }

  static void update(Connection conn, String query) {
    try {
      Statement s = conn.createStatement();
      s.executeUpdate(query);
      s.close();
    } catch (SQLException e) {
      Ui.println("SQL Exception in " + query);
      Ui.println(e.getMessage());
    }
  }

  static int QueryForId(Connection conn, SqlEnums command,
                        String tableName, String[] columns, String[] data) {
    // first, search the set for the object
    // if that fails, try a qeury
    try {
      String sql = QueryBuilder(conn, command, tableName, columns, data);
      Statement s = conn.createStatement();
      s.executeQuery(sql);
      if (command == SqlEnums.SELECT) {
        ResultSet rs = s.getResultSet();
        if (rs.next()) {
          return rs.getInt(1);
        }
        rs.close();
        s.close();
      }

    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return -1;
  }

  String getTableName();

  String[] getData();

  String[] getColumns();
}
