package classes;

import java.sql.Connection;

public class Archive extends BasicIdClass {
  public static final String tableName = "archives";
  public static final String[] columns = {"name", "path"};
  private final String name;
  private final String friendlyName;
  private final String path;

  public Archive(String friendlyName, String path) {
    super(Archive.tableName, Archive.columns, new String[]{friendlyName, path});
    this.path = path;
    this.name = path.substring(path.lastIndexOf("/") + 1);
    this.friendlyName = friendlyName;
  }

  private void upsert(Connection conn) {

  }

  public String getName() {
    return friendlyName;
  }

  public String getPath() {
    return path;
  }
}
