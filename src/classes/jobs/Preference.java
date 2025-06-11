package classes.jobs;

import java.sql.Connection;

public class Preference extends _data_class {
  private static final String tableName = "post_preferences";

  public Preference(Connection conn, String country_name) {
    super(conn, tableName, country_name);
  }

  public Preference(Connection conn, int id) {
    super(conn, id, tableName);
  }
}