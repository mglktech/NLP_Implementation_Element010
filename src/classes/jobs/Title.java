package classes.jobs;

import java.sql.Connection;

public class Title extends _data_class {
  private static final String tableName = "titles";

  public Title(Connection conn, String title_name) {
    super(conn, tableName, title_name);
  }

  public Title(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
