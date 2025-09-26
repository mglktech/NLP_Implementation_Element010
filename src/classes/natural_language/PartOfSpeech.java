package classes.natural_language;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// POSTag
public class PartOfSpeech extends _data_class {
  public static final String tableName = "postags";

  public PartOfSpeech(Connection conn, String data) {
    super(conn,tableName, data);
  }
  public PartOfSpeech(Connection conn, int id) {
    super(conn,id,tableName);
  }
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE TABLE IF NOT EXISTS POSTags (
        id SERIAL,
        data varchar(255) UNIQUE NOT NULL,
        PRIMARY KEY (id));
""");
  }
}
