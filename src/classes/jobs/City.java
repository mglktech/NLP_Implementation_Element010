package classes.jobs;

import java.sql.Connection;

public class City extends _data_class{
  public static final String tableName = "cities";
  public City(Connection conn, String data) {
    super(conn, tableName, data);
  }
}
