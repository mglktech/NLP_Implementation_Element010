package classes.natural_language;
import classes.base._id_class;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Archive extends _id_class {
  public static final String tableName = "archives";
  public static final String[] columns = {"name", "path"};
  private final String name;
  private final String friendlyName;
  private final String path;

  public Archive(Connection conn,String friendlyName, String path) {
    super(conn,Archive.tableName, Archive.columns, new String[]{friendlyName,
        path});
    this.path = path;
    this.name = path.substring(path.lastIndexOf("/") + 1);
    this.friendlyName = friendlyName;
  }

  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        CREATE TABLE IF NOT EXISTS archives (
        id SERIAL,
        name varchar(255) UNIQUE NOT NULL,
        path varchar(255) NOT NULL,
        PRIMARY KEY (id));
""");
  }

  public String getName() {
    return friendlyName;
  }

  public String getPath() {
    return path;
  }
}
