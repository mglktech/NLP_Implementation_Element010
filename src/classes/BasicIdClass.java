package classes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Hashtable;

public abstract class BasicIdClass implements SqlStatements {
  private static Connection conn;
  private final String tableName;
  private final String[] columns;
  private final String[] data;
  private int id = 0;

  public BasicIdClass(String tableName, String[] columns, String[] data) {
    this.tableName = tableName;
    this.columns = columns;
    this.data = data;
    assert conn != null;
    String selectIdQuery = SqlStatements.QueryBuilder(conn, SqlEnums.SELECT,
        tableName,
        columns, data);
    boolean verified = false;
    while (!verified) {
      this.setId(SqlStatements.cacheAndQuery(conn, selectIdQuery));
      if (this.id == 0) {
        // add them to the database
        String insertQuery = SqlStatements.QueryBuilder(conn, SqlEnums.INSERT,
            this.tableName, this.columns, this.data);
        this.setId(SqlStatements.cacheAndQuery(conn, insertQuery));
      }
      if (this.id > 0) {
        verified = true;
      }
    }


  }


  public static void setConnection(Connection conn) {
    BasicIdClass.conn = conn;
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getTableName() {
    return this.tableName;
  }

  public String[] getColumns() {
    return this.columns;
  }

  public String[] getData() {
    return this.data;
  }


}
