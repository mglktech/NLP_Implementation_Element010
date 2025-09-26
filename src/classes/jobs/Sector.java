package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Sector extends _data_class {
  private static final String tableName = "sectors";

  public Sector(Connection conn, String sector_name) {
    super(conn, tableName, sector_name);
  }

  public Sector(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        create table if not exists sectors (
            id serial primary key,
            data varchar(255) unique not null
        );
""");
  }
}
