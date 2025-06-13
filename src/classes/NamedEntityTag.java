package classes;
import classes.jobs._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class NamedEntityTag extends _data_class {
  public static final String tableName = "nertags";

  public NamedEntityTag(Connection conn, String data) {
    super(conn,tableName,data);
  }
  public NamedEntityTag(Connection conn, int id) {
    super(conn,id,tableName);
  }
  public static PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        CREATE TABLE IF NOT EXISTS nertags (
        id SERIAL,
        data varchar(255) UNIQUE,
        PRIMARY KEY (id));
""");
  }

}
