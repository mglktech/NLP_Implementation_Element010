package classes.jobs;

import java.sql.Connection;

public class Portal extends _data_class {
  private static final String tableName = "portals";

  public Portal(Connection conn, String portal_name) {
    super(conn, tableName, portal_name);
  }

  public Portal(Connection conn, int id) {
    super(conn, id, tableName);
  }
  public String toString() {
    return this.getData();
  }
}
