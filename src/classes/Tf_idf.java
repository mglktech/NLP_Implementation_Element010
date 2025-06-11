package classes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import static java.lang.Math.log10;

class TableOfTables extends Hashtable<Integer,Hashtable<Integer,Double>> {};

public class Tf_idf {
  private static Connection conn;
  private static TableOfTables documentTfIdfTable;

  public Tf_idf(Connection IncomingConnection) {
    // Term Frequency multiplied by the Inverse Document Frequency
    conn = IncomingConnection;
    try {
      Hashtable<Integer, Double> lemma_idfs = getLemmaIdfs();
      ResultSet rs_dltf = getrs_dltf();
      int docCount = getDocumentCount();
      documentTfIdfTable = new TableOfTables();
      Ui.reprint(true);
      for(int i=0;i<docCount;i++) {
        String pg = ProgressBar.make(i,docCount);
        Ui.print(pg+" hashing term frequencies... ");
        documentTfIdfTable.put(i,getTfIdf(rs_dltf,lemma_idfs,i));
      }
      Ui.print(ProgressBar.make(1,1)+" done.\n");
      Ui.reprint(false);
    } catch (SQLException e) {
      throw new RuntimeException("TF-IDF SQL Exception: " + e);
    }

  }
  public int getDocumentCount() throws SQLException{
    int docCount = 0;
    ResultSet docCountRS = conn.prepareStatement("""
              select count(id) from documents
              """).executeQuery();
    while(docCountRS.next()) {
      docCount = docCountRS.getInt(1);
    }
    return docCount;
  }
  public static Hashtable<Integer,Double> getTfIdf(ResultSet rs_dltf,
                                                   Hashtable<Integer, Double> lemma_idfs,
                                            int document_id) throws SQLException {
    Hashtable<Integer,Double> tf_idfTable = new Hashtable<>();
    rs_dltf.beforeFirst();
    while(rs_dltf.next()) {
      if(rs_dltf.getInt(1) == document_id) {
        int lemma_id =  rs_dltf.getInt(2);
        double tf =  rs_dltf.getDouble(3);
        tf_idfTable.put(lemma_id, tf * lemma_idfs.get(lemma_id));
      }
    }
    return tf_idfTable;
  }

  public static Hashtable<Integer, Double> getLemmaIdfs() throws SQLException {
    Hashtable<Integer, Double> idfs = new Hashtable<>();
    PreparedStatement stmt = conn.prepareStatement("""
        SELECT lemma_id , log10((select count(*) from documents) / count(DISTINCT sentences.document_id)+1) as idf FROM index
        join sentences on sentence_id = sentences.id
        join words on word_id = words.id
        join lemmas on lemma_id = lemmas.id
        group by lemma_id
""");
    // get idfs for All lemmas
    ResultSet rs = stmt.executeQuery();
    while (rs.next()) {
      idfs.put(rs.getInt(1), rs.getDouble(2));
    }
    return idfs;
  }

  public static ResultSet getrs_dltf() throws SQLException {
    PreparedStatement s = conn.prepareStatement("""
        SELECT document_id, lemma_id, log10(count(lemma_id)) as frequency FROM index
        join sentences on sentence_id = sentences.id
        join words on word_id = words.id
        join lemmas on lemma_id = lemmas.id
        group by document_id, lemma_id
        order by document_id
""",ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
    // this statement captures all lemma frequencies across all documents
    return s.executeQuery();
  }
}
