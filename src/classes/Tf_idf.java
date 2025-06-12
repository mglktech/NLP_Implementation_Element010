package classes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import static java.lang.Math.log10;

class TableOfTables extends Hashtable<Integer,Hashtable<Integer,Double>> {};

public class Tf_idf {
  private static Connection conn;
  private static final TableOfTables documentTfIdfTable = new TableOfTables();
  public static List<Map.Entry<Integer, Double>> sortedByValue(Hashtable<Integer,
      Double> scores) {
    return scores.entrySet()
        .stream()
        .sorted(Map.Entry.comparingByValue()).toList();
  }
  public static List<Map.Entry<Integer, Double>> topN(List<Map.Entry<Integer,
      Double>> _entries, int max)
  {
    List<Map.Entry<Integer, Double>> entries = new ArrayList<>();
    for (Map.Entry<Integer, Double> entry : _entries) {
      Integer key = entry.getKey();
      Double value = entry.getValue();
      Map.Entry<Integer, Double> _entry = new AbstractMap.SimpleEntry<>(key, value);
      entries.add(_entry);
    }
    int size = entries.size();
    int offset = size - max;
    if (max < 0) {offset = 0;}
    List<Map.Entry<Integer, Double>> FinalEntries = entries.subList(offset, size);
    Collections.reverse(FinalEntries);
    //return entries.subList(offset, size).reversed();
    return FinalEntries;
  }
  public static void initialize(Connection IncomingConnection) {
    conn = IncomingConnection;
    try {
      //create_views(conn);

      //Hashtable<Integer, Double> lemma_idfs = getLemmaIdfs();
      //ResultSet rs_dltf = getrs_dltf();
      Ui.println("Database Synchronizing...");
      ResultSet rs = conn.prepareStatement("""
        SELECT * FROM view_tf_idfs
        """).executeQuery();
      int current_document_id = 0;
      Hashtable<Integer,Double> cur_doc_tf_idf = new Hashtable<>();
      while(rs.next())
      {
        if(current_document_id != rs.getInt("document_id")) {
          documentTfIdfTable.put(current_document_id, cur_doc_tf_idf);
          cur_doc_tf_idf = new  Hashtable<>();
          current_document_id = rs.getInt("document_id");
          // the next document has started
        }
        cur_doc_tf_idf.put(rs.getInt("lemma_id"), rs.getDouble("tf_idf"));
      }
      Ui.println("Synchronization complete. "+documentTfIdfTable.size() + " documents");
    } catch (SQLException e) {
      throw new RuntimeException("TF-IDF SQL Exception: " + e);
    }
  }


  public static Hashtable<Integer,Double> score(int[] incoming_lemma_ids) {
    // given an array of lemmas, go through each document summing the tf-idf
    // scores from each matching lemma in that document.
    Hashtable<Integer,Double> doc_scores = new Hashtable<>();
    for(int i = 0; i < documentTfIdfTable.size(); i++) {
      Hashtable<Integer, Double> dt = documentTfIdfTable.get(i);
      if(dt == null) {
        continue;
      }
      double doc_score = 0;
      for (int incomingLemmaId : incoming_lemma_ids) {
        if (dt.containsKey(incomingLemmaId)) {
          doc_score += dt.get(incomingLemmaId);
        }
      }
      doc_scores.put(i, doc_score);
    }
    return doc_scores;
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

  public static void create_views(Connection conn) throws SQLException{
   conn.prepareStatement("""
        CREATE VIEW public.view_tfs
         AS
         SELECT sentences.document_id,
            words.lemma_id,
            log10(count(words.lemma_id)::double precision) + 1::double precision AS frequency
           FROM index
             JOIN sentences ON index.sentence_id = sentences.id
             JOIN words ON index.word_id = words.id
             JOIN lemmas ON words.lemma_id = lemmas.id
          GROUP BY sentences.document_id, words.lemma_id
          ORDER BY sentences.document_id;
""").execute();
   conn.prepareStatement("""
        CREATE VIEW public.view_idfs
         AS
         SELECT words.lemma_id,
            log10(((( SELECT count(*) AS count
                   FROM documents)) / count(DISTINCT sentences.document_id) + 1)::double precision) AS idf
           FROM index
             JOIN sentences ON index.sentence_id = sentences.id
             JOIN words ON index.word_id = words.id
             JOIN lemmas ON words.lemma_id = lemmas.id
          GROUP BY words.lemma_id;
   """).execute();
   conn.prepareStatement("""
        CREATE OR REPLACE VIEW public.view_tf_idfs
         AS
         SELECT view_tfs.document_id,
            view_tfs.lemma_id,
            view_tfs.frequency * view_idfs.idf AS tf_idf
           FROM view_tfs
             JOIN view_idfs ON view_tfs.lemma_id = view_idfs.lemma_id;
    """).execute();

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
