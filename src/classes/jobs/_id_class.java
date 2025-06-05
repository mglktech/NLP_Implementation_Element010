package classes.jobs;

import classes.PostgreSQL_JDBC;
import classes.Ui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public abstract class _id_class implements SqlInitializable{
  private int id;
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
    this.tableName = tableName;
    this.columns = columns;
    this.column_data = column_data;
    // assume we will insert this _id_class if we are not instantiating it
    // with an id.
    try {
      String preparedStatement =
          SqlStatements.QueryBuilder(conn, SqlEnums.INSERT,
              this.tableName,this.columns,column_data);
      Statement s =  conn.createStatement();
      s.execute(preparedStatement);
      ResultSet rs = s.getResultSet();
      rs.next();
      this.id = rs.getInt(1);
      //Ui.println("record added to "+this.tableName+" under id: "+this.id);
    }
    catch(Exception e) {
      //e.printStackTrace();
      //Ui.println("Warning: " + e.getMessage());
      // if there is an error here, it may be because the object already exists.
      try {
        // try and select it instead
        String query = SqlStatements.QueryBuilder(conn,
            SqlEnums.SELECT,tableName,columns,column_data);
        Statement s =  conn.createStatement();
        ResultSet rs = s.executeQuery(query);
        while(rs.next()) {
          this.setId(rs.getInt(1));
        }

      }
      catch(Exception e2) {
        Ui.println("Fatal error: " + e2.getMessage());
        Ui.println("Object not selected after insertion failed");
        e2.printStackTrace();
      }
    }
  }
  public _id_class(Connection conn, int id, String tableName,String[] columns) {
    // instantiated with an id, this must be an existing database object.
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

    }
  }

  protected void setId(int id) {
    this.id = id;
  }
  public int getId(){
    if(id == 0) {
      // this object is not a database-retrieved object
      // ensure it is inserted, returning id.
    }
    return id;
  }

  public String[] getColumn_data() {
    return column_data;
  }
}
