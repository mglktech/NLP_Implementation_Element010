package classes.jobs;

import java.sql.Connection;

public class Benefit extends _data_class {
  private static final String tableName = "benefits";

  public Benefit(Connection conn, String benefit_name) {
    super(conn, tableName, benefit_name);
  }

  public Benefit(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
