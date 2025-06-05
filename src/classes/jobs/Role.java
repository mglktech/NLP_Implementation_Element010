package classes.jobs;

import java.sql.Connection;

public class Role extends _data_class {
  private static final String tableName = "roles";
  public Role(Connection conn,String role_name) {
    super(conn,tableName,role_name);
  }
  public Role(Connection conn, int id) {
    super(conn,id,tableName);
  }
}
