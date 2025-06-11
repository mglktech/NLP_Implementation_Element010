package classes.jobs;

import java.sql.Connection;

public class Sector extends _data_class {
  private static final String tableName = "sectors";

  public Sector(Connection conn, String sector_name) {
    super(conn, tableName, sector_name);
  }

  public Sector(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
