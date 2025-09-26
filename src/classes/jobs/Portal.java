package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Portal extends _data_class {
  private static final String tableName = "portals";

  public Portal(Connection conn, String portal_name) {
    super(conn, tableName, portal_name);
  }

  public Portal(Connection conn, int id) {
    super(conn, id, tableName);
  }
  public String toString() {
    return this.getData();
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists portals (
        id serial primary key,
        data varchar(255) unique not null
    );
""");
  }
}
