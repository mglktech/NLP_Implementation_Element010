package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Title extends _data_class {
  private static final String tableName = "titles";

  public Title(Connection conn, String title_name) {
    super(conn, tableName, title_name);
  }

  public Title(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        create table if not exists titles (
            id serial primary key,
            data varchar(255) unique not null
        );
""");
  }
}
