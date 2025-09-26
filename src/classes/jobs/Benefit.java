package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Benefit extends _data_class {
  private static final String tableName = "benefits";

  public Benefit(Connection conn, String benefit_name) {
    super(conn, tableName, benefit_name);
  }

  public Benefit(Connection conn, int id) {
    super(conn, id, tableName);
  }
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists benefits (
        id serial primary key,
        data text
    );
""");
  }
}
