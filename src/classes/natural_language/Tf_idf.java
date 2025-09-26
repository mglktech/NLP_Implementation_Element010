package classes.natural_language;

import classes.base.Ui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

class TableOfTables extends Hashtable<Integer,Hashtable<Integer,Double>> {

};

public class Tf_idf {
  private static Connection conn;
  private static final TableOfTables documentTfIdfTable = new TableOfTables();
  private static TableOfTables userTfIdfTable = new TableOfTables();
  public static int[] topN_ids;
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
    topN_ids = new int[FinalEntries.size()];
    int count = 0;
    for(Map.Entry<Integer, Double> entry : FinalEntries) {
      topN_ids[count] =  entry.getKey();
      count+=1;
    }
    //return entries.subList(offset, size).reversed();
    return FinalEntries;
  }
  public static void initialize(Connection IncomingConnection) {
    conn = IncomingConnection;
    try {
      sync_views(conn);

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
  public static void sync_views(Connection conn) {
    // three try/catches to create three views
    try {
      create_view_tfs(conn).execute();
    }
    catch(SQLException e) {
      // the view already exists. skip this
    }
    try {
      create_view_idfs(conn).execute();
    }
    catch(SQLException e) {
      // the view already exists. skip this
    }
    try {
      create_view_tf_idfs(conn).execute();
    }
    catch(SQLException e) {
      // the view already exists. skip this
    }
  }
  public static Hashtable<Integer,Hashtable<Integer,Double>> getLastUserScore() {
    return userTfIdfTable;
  }

  public static Hashtable<Integer,Double> score(int[] incoming_lemma_ids) {
    // given an array of lemmas, go through each document summing the tf-idf
    // scores from each matching lemma in that document.
    Hashtable<Integer,Double> doc_scores = new Hashtable<>();
    userTfIdfTable = new TableOfTables();
    for(int i = 0; i < documentTfIdfTable.size(); i++) {
      Hashtable<Integer, Double> dt = documentTfIdfTable.get(i);
      if(dt == null) {
        continue;
      }
      Hashtable<Integer,Double> documentLemmaScores = new Hashtable<>();
      double doc_score = 0;
      for (int incomingLemmaId : incoming_lemma_ids) {
        if (dt.containsKey(incomingLemmaId)) {
          // copy this pair into a results table for this document
          documentLemmaScores.put(incomingLemmaId, dt.get(incomingLemmaId));
          doc_score += dt.get(incomingLemmaId);
        }
      }
      userTfIdfTable.put(i,documentLemmaScores);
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
  public static PreparedStatement create_view_tfs(Connection conn) throws SQLException{
    return conn.prepareStatement("""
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
""");
  }
  public static PreparedStatement create_view_idfs(Connection conn) throws SQLException{
    return conn.prepareStatement("""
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
   """);
  }
  public static PreparedStatement create_view_tf_idfs(Connection conn) throws SQLException{
    return conn.prepareStatement("""
        CREATE VIEW public.view_tf_idfs
         AS
         SELECT view_tfs.document_id,
            view_tfs.lemma_id,
            view_tfs.frequency * view_idfs.idf AS tf_idf
           FROM view_tfs
             JOIN view_idfs ON view_tfs.lemma_id = view_idfs.lemma_id;
    """);
  }

  }
