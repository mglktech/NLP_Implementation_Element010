package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Preference extends _data_class {
  private static final String tableName = "post_preferences";

  public Preference(Connection conn, String country_name) {
    super(conn, tableName, country_name);
  }

  public Preference(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists post_preferences (
        id serial primary key,
        data varchar(255) unique not null
    );
""");
  }
}