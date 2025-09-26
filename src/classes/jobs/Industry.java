package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Industry extends _data_class {
  private static final String tableName = "industries";

  public Industry(Connection conn, String industry_name) {
    super(conn, tableName, industry_name);
  }

  public Industry(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists industries (
        id serial primary key,
        data varchar(255) unique not null
    );
""");
  }
}
