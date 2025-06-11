package classes.jobs;

import java.sql.Connection;

public class Industry extends _data_class {
  private static final String tableName = "industries";

  public Industry(Connection conn, String industry_name) {
    super(conn, tableName, industry_name);
  }

  public Industry(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
