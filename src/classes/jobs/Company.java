package classes.jobs;

import java.sql.Connection;

public class Company extends _id_class {
  public static final String tableName = "companies";
  public static final String[] columns = {"name"};
  private final String name;

  public Company(Connection conn, String name) {
    super(conn, tableName, columns, new String[]{name});
    this.name = name;

  }

  public Company(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.name = columnData[1];

  }
  public String toString() {
    return this.name;
  }
  // TODO: Decide whether these subclasses are gonna use toString() or
  //  get[ColumnName]()
  public String getName() {
    return name;
  }
}
