package classes.natural_language;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class IndexValue extends _id_class {
  public static final String tableName = "index";
  public static final String[] columns = {"sentence_id", "word_id",
      "sentence_order"};
  int sentence_id;
  int word_id;
  int order;

  IndexValue(Connection conn, int sentence_id, int word_id, int order) {
    super(conn,IndexValue.tableName, IndexValue.columns,
        new String[]{Integer.toString(sentence_id),
            Integer.toString(word_id), Integer.toString(order)});
    this.sentence_id = sentence_id;
    this.word_id = word_id;
    this.order = order;
  }
  public IndexValue(Connection conn, int id) {
    super(conn,id,tableName,columns);
    String[] columnData = this.getColumn_data();
    this.sentence_id = Integer.parseInt(columnData[1]);
    this.word_id = Integer.parseInt(columnData[2]);
    this.order = Integer.parseInt(columnData[3]);
  }

  public int getSentence_id() {
    return sentence_id;
  }

  public int getWord_id() {
    return word_id;
  }

  public int getOrder() {
    return order;
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE TABLE IF NOT EXISTS index (
        id SERIAL,
        sentence_id int NOT NULL,
        word_id int NOT NULL,
        sentence_order int NOT NULL,
        PRIMARY KEY (id),
        FOREIGN KEY (sentence_id) REFERENCES sentences(id),
        FOREIGN KEY (word_id) REFERENCES words(id));
""");
  }
}
