package classes;

import classes.jobs._id_class;

import java.sql.*;
import java.util.*;






record _idvPrep(Sentence s, Word w, int orderVal) {
  public int[] deconstruct() {
    int sid = s.getId();
    int wid = w.getId();
    return new int[]{s.getId(),
        w.getId(),
        orderVal};
  }
}


public class Document extends _id_class {
  public static final String tableName = "documents";
  public static final String[] columns = {"filepath", "archive_id"};
  //private final Archive archive;
  private final int archive_id;
  private final String path;

  public Document(Connection conn,int archive_id, String path) {
    super(conn,Document.tableName, Document.columns, new String[]{path,
        Integer.toString(archive_id)});
    this.archive_id = archive_id;
    this.path = path;
  }
  public Document(Connection conn, int id) {
    super(conn,id,Document.tableName,Document.columns);
    String[] columnData = this.getColumn_data();
    this.path = columnData[1];
    this.archive_id = Integer.parseInt(columnData[2]);
  }
  public static PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE TABLE IF NOT EXISTS documents (
            id SERIAL,
            filepath varchar(255) NOT NULL,
            archive_id int NOT NULL,
            PRIMARY KEY (id),
            FOREIGN KEY (archive_id) REFERENCES archives(id));
""");
  }
  public String getPath() {
    return path;
  }

  public int getArchiveId() {
    return archive_id;
  }
}


