package classes.jobs;

import java.sql.Connection;

public class Country extends _data_class {
  private static final String tableName = "countries";

  public Country(Connection conn, String country_name) {
    super(conn, tableName, country_name);

  }

  public Country(Connection conn, int id) {
    super(conn, id, tableName);
  }
}

