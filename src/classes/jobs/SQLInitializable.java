package classes.jobs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public interface SQLInitializable {
  int getId();

  String getTableName();

  String[] getColumns();
  PreparedStatement createTable(Connection conn) throws SQLException;
  default PreparedStatement createIndex(Connection conn) throws SQLException {
    return null;
  }
}
