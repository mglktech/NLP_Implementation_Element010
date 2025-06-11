package classes.jobs;

import java.sql.Connection;

public class WorkType extends _data_class {
  private static final String tableName = "work_types";

  public WorkType(Connection conn, String work_type_name) {
    super(conn, tableName, work_type_name);
  }

  public WorkType(Connection conn, int id) {
    super(conn, id, tableName);
  }
}
