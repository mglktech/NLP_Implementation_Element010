package classes.jobs;

import java.sql.Connection;

public class Company extends _id_class {
  public static final String tableName = "companies";
  public static final String[] columns = {"name","size"};
  private final String name;
  private final int size;

  public Company(Connection conn, String name, int size) {
    super(conn,tableName,columns,new String[]{name, String.valueOf(size)});
    this.name = name;
    this.size = size;
  }
  public Company(Connection conn,int id) {
    super(conn,id,tableName,columns);
    String[] columnData = this.getColumn_data();
    this.name = columnData[0];
    this.size = Integer.parseInt(columnData[1]);
  }
  public String getName() {
    return name;
  }
  public int getSize() {
    return size;
  }
}
