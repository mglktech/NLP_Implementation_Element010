package classes.base;

import classes.jobs.SqlEnums;
import classes.base.SQLInitializable;
import classes.jobs.SqlStatements;

import java.sql.*;

public abstract class _id_class implements SQLInitializable {
  private int id;
  private Connection conn;
  private String tableName;
  private String[] columns;
  private String[] column_data;

  //private String[] data;
  public String getTableName() {
    return this.tableName;
  }

  public String[] getColumns() {
    return columns;
  }

  private void initialize(Connection conn, String tableName, String[] columns,
                          String[] column_data, SqlEnums method) {
    this.conn = conn;
    this.tableName = tableName;
    this.columns = columns;
    this.column_data = column_data;
    this.setIdFromDbUsing(method);
  }

  // if primaryMethod has been defined, be sure to use it to build the class!
  public _id_class(Connection conn, String tableName, String[] columns,
                   String[] column_data, SqlEnums primaryMethod) {
    initialize(conn, tableName, columns, column_data, primaryMethod);
  }

  public _id_class(Connection conn, String tableName, String[] columns,
                   String[] column_data) {
    initialize(conn, tableName, columns, column_data, SqlEnums.SELECT);

    //this.id = setIdFromDbUsingSelect();
    // depending on how this class is initialized, we may want to set ID
    // using select or set ID using insert first.

  }

  private void setIdFromDbUsing(SqlEnums primaryMethod) {
    assert primaryMethod != null;
    if (primaryMethod == SqlEnums.INSERT) {
      // run the insert method first
      try {
        // insert into db returning id
        this.id = setIdFromDbUsingInsert();
      } catch (SQLException e) {
        try {
          // insertion failed
          // set id from db using select instead
          this.id = setIdFromDbUsingSelect();
        } catch (SQLException ex) {
          // the object could not be selected after insertion failed.
          throw new RuntimeException("The object could not be selected after " +
              "insertion failed.");
        }
      }
    }
    if (primaryMethod == SqlEnums.SELECT) {
      // run the select method
      try {
        this.id = setIdFromDbUsingSelect();
      } catch (SQLException ex) {
        // this ID could not be selected, try inserting it instead
        try {
          this.id = setIdFromDbUsingInsert();
        } catch (Exception exe) {
          // The object could not be inserted after selection failed.
          throw new RuntimeException("The object could not be inserted after " +
              "selection failed.");
        }
      }

    }
  }

  private int setIdFromDbUsingInsert() throws SQLException {
    String preparedStatement =
        SqlStatements.QueryBuilder(conn, SqlEnums.INSERT,
            this.tableName, this.columns, column_data);
    return SqlStatements.cacheAndQuery(conn, preparedStatement);
  }

  private int setIdFromDbUsingSelect() throws SQLException {
    String query = SqlStatements.QueryBuilder(conn,
        SqlEnums.SELECT, tableName, columns, column_data);
    return SqlStatements.cacheAndQuery(conn, query);
  }

  public _id_class(Connection conn, int id, String tableName, String[] columns) {
    // instantiated with an id, this must be an existing database object.
    this.conn = conn;
    this.tableName = tableName;
    this.columns = columns;
    this.id = id;
    this.column_data = new String[columns.length + 1];
    String st = SqlStatements.QueryBuilder(conn,
        SqlEnums.SELECT_ALL, this.tableName, new String[]{"id"},
        new String[]{Integer.toString(id)});
    // find id in table and return columns / data
    try {
      Statement s = conn.createStatement();
      ResultSet rs = s.executeQuery(st);
      while (rs.next()) {
        for (int j = 0; j < columns.length + 1; j++) {
          this.column_data[j] = rs.getString(j + 1);
        }
      }
    } catch (Exception e) {
      e.printStackTrace(
      );
      System.exit(-1);
    }
  }

  public int getId() {
    assert this.id != 0;
    return this.id;
  }
  public Connection getConnection() {
    return this.conn;
  }

  public String[] getColumn_data() {
    return column_data;
  }
}
