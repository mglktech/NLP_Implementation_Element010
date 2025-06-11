package classes.jobs;

import java.sql.Connection;

public class Qualification extends _data_class {
  private static final String tableName = "qualifications";

  public Qualification(Connection conn, String qualification_name) {
    super(conn, tableName, qualification_name);
  }

  public Qualification(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
