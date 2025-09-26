package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class WorkType extends _data_class {
  private static final String tableName = "work_types";

  public WorkType(Connection conn, String work_type_name) {
    super(conn, tableName, work_type_name);
  }

  public WorkType(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""

create table if not exists work_types (
   id serial primary key,
   data varchar(255) unique not null
);""");
  }
}
