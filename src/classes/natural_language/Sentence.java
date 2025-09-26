package classes.natural_language;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Sentence extends _id_class {
  // refer to document
  public static final String tableName = "sentences";
  public static final String[] columns = {"document_id", "document_order"};
  int document_id;
  int order;

  public Sentence(Connection conn,int document_id, int order) {
    super(conn,Sentence.tableName, Sentence.columns,
        new String[]{Integer.toString(document_id), Integer.toString(order)});
    this.document_id = document_id;
    this.order = order;
  }

  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE TABLE IF NOT EXISTS sentences (
        id SERIAL,
        document_id int NOT NULL,
        document_order int NOT NULL,
        PRIMARY KEY (id),
        FOREIGN KEY (document_id) REFERENCES documents(id));
    """);
  }
  public int getDocument_id() {
    return document_id;
  }
  public int getOrder() {
    return order;
  }

}
