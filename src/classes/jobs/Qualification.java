package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Qualification extends _data_class {
  private static final String tableName = "qualifications";

  public Qualification(Connection conn, String qualification_name) {
    super(conn, tableName, qualification_name);
  }

  public Qualification(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists qualifications (
        id serial primary key,
        data varchar(255) unique not null
    );
""");
  }
}
