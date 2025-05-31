import classes.*;
import opennlp.tools.cmdline.postag.POSTaggerFineGrainedReportListener;

import java.io.IOException;
import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.List;

public class Main {
  public static PostgreSQL_JDBC db;
    public static void create_database_connection(String db_name) {
        String url = String.format("jdbc:postgresql://%s:%s/%s","localhost",
            "5432",db_name);
        db = new PostgreSQL_JDBC(url,
            "JavaApp","0000");
        // NaturalLanguage
        // JavaApp
        // 000
    }
   public static void read_archive(Connection conn, Archive archive) {
       Ui.println("Reading "+archive.getPath()+"...");
       List<Pair<Document,String>> contents = DocumentParser.extract(conn,archive);
       Ui.println(archive.getName()+" has " + contents.size() + " records");
       int max = contents.size();
       int count = 0;
       List<ParsedDocument> parsedDocuments = new ArrayList<>();
       Ui.reprint(true);
       List<Duration> duration = new ArrayList<>();
       Duration timeTakenOfLastDocument = Duration.ZERO;
       Duration allDurations = Duration.ZERO;
       Duration avgTimeTaken = Duration.ZERO;
       Duration maxTimeTaken = Duration.ZERO;
       for(Pair<Document,String> pair : contents) {

           String bar = ProgressBar.make((double) count / max, 20);
           Ui.print(bar + " Processing Tokens from "+pair.getKey().getPath()+"..." +
               " (parseTime: "+timeTakenOfLastDocument.toMillis()+"ms / "+
               avgTimeTaken.toMillis()+"ms avg / "+maxTimeTaken.toMillis()+"ms " +
               "max)) / "+SqlStatements.cacheSize()+" items");
           Instant time_start = Instant.now();
           ParsedDocument result =
               DocumentParser.prepareSentences(PostgreSQL_JDBC.conn,
                   pair);
           Instant time_end = Instant.now();
           timeTakenOfLastDocument = Duration.between(time_start,time_end);
           duration.add(timeTakenOfLastDocument);
           allDurations = allDurations.plus(timeTakenOfLastDocument);
           avgTimeTaken = allDurations.dividedBy(duration.size());
           if(timeTakenOfLastDocument.toMillis() > maxTimeTaken.toMillis()) {
               maxTimeTaken = timeTakenOfLastDocument;
           }
           parsedDocuments.add(result);
           // the above creates a set of prepared statements to upsert all
           // necessary tokens, lemmas, postags and nertags.

           count+=1;
       }
       Ui.reprint(false);
       Ui.println("Done reading "+archive.getPath());
   }
   public static void setup() {
      
   }
   public static Integer[] getSentencesForDocument(int document_id) {
     List<Integer> sentence_ids = new ArrayList<>();
     try {


       String query =
           "SELECT id FROM sentences WHERE document_id = " + document_id +
               " ORDER BY id";
       Statement s = PostgreSQL_JDBC.conn.createStatement();
       ResultSet rs = s.executeQuery(query);
       //s.close();
       while (rs.next()) {
         assert false;
         sentence_ids.add(rs.getInt("id"));
       }
       rs.close();
       s.close();
     } catch (Exception e) {
       e.printStackTrace();
     }
     return sentence_ids.toArray(new Integer[0]);
   }
   public static ResultSet getWordData(int sentence_id_min,
                                       int sentence_id_max) {

        try {
            PreparedStatement nextStatement =
                PostgreSQL_JDBC.conn.prepareStatement("""
                select index.sentence_id,
                tokens.data AS token_data,
                postags.data AS postag_data,
                lemmas.data as lemma_data
                from index
                join words on index.word_id = words.id
                join tokens on words.token_id = tokens.id
                join postags on words.postag_id = postags.id
                join lemmas on words.lemma_id = lemmas.id
                where sentence_id between ? and ?;""");
            nextStatement.setInt(1, sentence_id_min);
            nextStatement.setInt(2, sentence_id_max);
            return nextStatement.executeQuery();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return null;

   }
   public static int getUserDefinedId() {
     int id = 0;
     while(id == 0) {
       String _id = Ui.input("Please enter a unique ID: ");
       try {
         id = Integer.parseInt(_id);
       }
       catch (NumberFormatException e) {
         Ui.println("Error: " + e.getMessage());
       }
     }
     return id;
   }
    public static void findCVById() {
        int id = getUserDefinedId();
        try {

            Integer[] sentences = getSentencesForDocument(id);
            if(sentences.length == 0) {
                Ui.println("No sentence data found for document " + id);
                return;
            }
            int min = sentences[0];
            int max = sentences[sentences.length-1];
            ResultSet wordData = getWordData(min, max);

            int lastSentenceId = 0;
            while(wordData.next()) {
                if(lastSentenceId < wordData.getInt("sentence_id")) {
                    lastSentenceId = wordData.getInt("sentence_id");
                    System.out.print("\n");
                }
                System.out.print(wordData.getString("token_data")+" ");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static void findJobDescriptionById() {
      int id = getUserDefinedId();
      String[] cols = JobDescription.find(id);
      assert cols != null;
      JobDescription.print(cols);

    }
  public static void apply_latest_patch() {
    // read the job descriptions from zip and put them into the database.

      JobDescription.create_table();
      JobDescription.extract_csv("./src/archives/job_descriptions.csv");
      Ui.println("Completed!");


  }
    /**
     * The main function, runs the entire program
     * @param args Unused arguments that can be passed while running the main function
     */

    public static void main(String[] args) throws SQLException {
        create_database_connection("NaturalLanguage");
      try {
        db.connect();
      }
      catch(Exception e) {
        e.printStackTrace();
      }
      BasicIdClass.setConnection(PostgreSQL_JDBC.conn);
        //apply_latest_patch();
        String[] options = {"Browse CV", "Find Job Description"};
        while(true) {
            int choice = Ui.Menu(options);
            switch(choice) {
                case 1:findCVById();
                  break;
              case 2: findJobDescriptionById();
              break;
              default:
                throw new IllegalStateException("Unexpected value: " + choice);
            }
        }



    }

}