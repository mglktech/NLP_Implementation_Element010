package classes.natural_language;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Word extends _id_class {
  public static final String tableName = "words";
  public static final String[] columns = {"token_id", "postag_id", "lemma_id"};
  // nertag_id
  int tokenId;
  int posId;
  int lemmaId;
  int nerTagId;

  public Word(Connection conn, int tokenId, int posId, int lemmaId,
       int nerTagId) {
    super(conn,Word.tableName, Word.columns,
        new String[]{Integer.toString(tokenId),
            Integer.toString(posId), Integer.toString(lemmaId),
//            Integer.toString(NERTag.getId())});
            null});
    this.tokenId = tokenId;
    this.posId = posId;
    this.lemmaId = lemmaId;
    this.nerTagId = nerTagId;
  }
  public Word(Connection conn,int id) {
    super(conn,id,tableName,columns);
    String[] columnData = this.getColumn_data();
    this.tokenId = Integer.parseInt(columnData[1]);
    this.posId = Integer.parseInt(columnData[2]);
    this.lemmaId = Integer.parseInt(columnData[3]);
    this.nerTagId = Integer.parseInt(columnData[4]);

  }
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        CREATE TABLE IF NOT EXISTS words (
              id SERIAL,
              token_id int NOT NULL,
              postag_id int NOT NULL,
              lemma_id int NOT NULL,
              nertag_id int,
              PRIMARY KEY (id),
              FOREIGN KEY (token_id) REFERENCES tokens(id),
              FOREIGN KEY (postag_id) REFERENCES postags(id),
              FOREIGN KEY (lemma_id) REFERENCES lemmas(id),
              FOREIGN KEY (nertag_id) REFERENCES nertags(id)
              );
""");
  }

  public int getToken_id() {
    return tokenId;
  }

  public int getPos_id() {
    return posId;
  }

  public int getLemma_id() {
    return lemmaId;
  }

  public int getNerTag_Id() {
    return nerTagId;
  }
}
