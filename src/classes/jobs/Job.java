package classes.jobs;
import java.sql.*;

interface SqlInitializable {
  int getId();

  String getTableName();

  String[] getColumns();
  PreparedStatement createTable(Connection conn) throws SQLException;
  default PreparedStatement createIndex(Connection conn) throws SQLException {
    return null;
  }
}


