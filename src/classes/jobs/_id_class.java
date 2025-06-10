package classes.jobs;

import classes.PostgreSQL_JDBC;
import classes.Ui;

import java.sql.*;
import java.util.Arrays;

public abstract class _id_class implements SqlInitializable {
  private int id = 0;
  private final Connection conn;
  private final String tableName;
  private final String[] columns;
  private final String[] column_data;

  //private String[] data;
  public String getTableName() {
    return this.tableName;
  }

  public String[] getColumns() {
    return columns;
  }

  public _id_class(Connection conn, String tableName, String[] columns,
                   String[] column_data) {
    this.conn = conn;
    this.tableName = tableName;
    this.columns = columns;
    this.column_data = column_data;
    this.id = setIdFromDbUsingSelect();
    // assume we will insert this _id_class if we are not instantiating it
    // with an id.


  }

  private int setIdFromDbUsingInsert() {
    try {
      String preparedStatement =
          SqlStatements.QueryBuilder(conn, SqlEnums.INSERT,
              this.tableName, this.columns, column_data);
      Statement s = conn.createStatement();
      s.execute(preparedStatement);
      ResultSet rs = s.getResultSet();
      if (rs.next()) {
        int _id = rs.getInt(1);
        if (_id != 0) {
          return _id;
        }
      }
      //Ui.println("record added to "+this.tableName+" under id: "+this.id);
    } catch (Exception e) {
      // Fatal error, id was not returned by sqlStatement
      throw new RuntimeException(e);
    }
    return 0;
  }

  private int setIdFromDbUsingSelect() {
    String query = "";
    try {
      // try and select it instead
      query = SqlStatements.QueryBuilder(conn,
          SqlEnums.SELECT, tableName, columns, column_data);
      Statement s = conn.createStatement();
      ResultSet rs = s.executeQuery(query);
      while(rs.next()) {
        int _id = rs.getInt(1);
        if (_id != 0) {
          return _id;
        }
      }
        throw new SQLException();

    } catch (SQLException e) {
      //Ui.println(query);
      return setIdFromDbUsingInsert();
    }
  }

  public _id_class(Connection conn, int id, String tableName,String[] columns) {
    // instantiated with an id, this must be an existing database object.
    this.conn = conn;
    this.tableName = tableName;
    this.columns = columns;
    this.id = id;
    this.column_data = new String[columns.length + 1];
    String st = SqlStatements.QueryBuilder(conn,
        SqlEnums.SELECT_ALL,this.tableName,new String[]{"id"},
        new String[]{Integer.toString(id)});
    // find id in table and return columns / data
    try {
      Statement s =  conn.createStatement();
      ResultSet rs = s.executeQuery(st);
      while(rs.next()) {
        for(int j = 0; j < columns.length + 1; j++) {
          this.column_data[j] = rs.getString(j+1);
        }
      }
    }catch(Exception e) {
        e.printStackTrace(
        );
        System.exit(-1);
    }
  }

  public int getId(){
    assert this.id != 0;
    return this.id;
  }

  public String[] getColumn_data() {
    return column_data;
  }
}
