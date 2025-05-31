package classes;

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


public class Document extends BasicIdClass {
  public static final String tableName = "documents";
  public static final String[] columns = {"filepath", "archive_id"};
  private final Archive archive;
  private final String path;

  Document(Archive archive, String path) {
    super(Document.tableName, Document.columns, new String[]{path,
        Integer.toString(archive.getId())});
    this.archive = archive;
    this.path = path;
  }

  private void upsert(Connection conn) {

  }

  public String getPath() {
    return path;
  }

  public Archive getArchive() {
    return archive;
  }
}


