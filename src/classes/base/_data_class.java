package classes.base;

import classes.jobs.SqlEnums;
import classes.jobs.SqlStatements;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public abstract class _data_class extends _id_class {
  private static final String[] columns = {"data"};
  private String data;

  public String getData() {
    return this.data;
  }

  public _data_class(Connection conn, String tableName, String data) {
    super(conn, tableName, columns, new String[]{data});
    this.data = data;

  }

  public _data_class(Connection conn, int id, String tableName) {
    super(conn, id, tableName, columns);
    try {
      String query = SqlStatements.QueryBuilder(conn,
          SqlEnums.SELECT_ALL, tableName, new String[]{"id"},
          new String[]{Integer.toString(id)});
      //Ui.println(query);
      Statement s = conn.createStatement();
      ResultSet rs = s.executeQuery(query);
      rs.next();
      this.data = rs.getString("data");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public String print() {
    return this.data;
  }

}
