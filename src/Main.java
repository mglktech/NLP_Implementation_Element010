import classes.*;
import java.io.IOException;
import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.List;

public class Main {
    public static PostgreSQL_JDBC postgresql;
    public static void create_database_connection(String db_name) {
        String url = String.format("jdbc:postgresql://%s:%s/%s","localhost",
            "5432",db_name);
        postgresql = new PostgreSQL_JDBC(url,
            "JavaApp","0000");
        // NaturalLanguage
        // JavaApp
        // 0000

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
    public static void getRandomCV() {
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
        try {
            assert postgresql != null;
            postgresql.connect();
            List<Integer> sentence_ids = new ArrayList<>();
            String query = "SELECT id FROM sentences WHERE document_id = "+id+
                " ORDER BY id";
            Statement s = PostgreSQL_JDBC.conn.createStatement();
            ResultSet rs = s.executeQuery(query);
            while(rs.next()) {
                sentence_ids.add(rs.getInt("id"));
            }
            int min = sentence_ids.getFirst();
            int max = sentence_ids.getLast();
            PreparedStatement nextStatement =
                PostgreSQL_JDBC.conn.prepareStatement("""
                select index.sentence_id,
                index.word_id,
                tokens.data AS token_data,
                postags.data AS postag_data,
                lemmas.data as lemma_data
                from index
                join words on index.word_id = words.id
                join tokens on words.token_id = tokens.id
                join postags on words.postag_id = postags.id
                join lemmas on words.lemma_id = lemmas.id
                where sentence_id between ? and ?;""");
            nextStatement.setInt(1, min);
            nextStatement.setInt(2, max);
            ResultSet r_s = nextStatement.executeQuery();
            int lastSentenceId = 0;
            while(r_s.next()) {
                if(lastSentenceId < r_s.getInt("sentence_id")) {
                    lastSentenceId = r_s.getInt("sentence_id");
                    System.out.print("\n");
                }
                System.out.print(r_s.getString("token_data")+" ");
            }



        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * The main function, runs the entire program
     * @param args Unused arguments that can be passed while running the main function
     */
    public static void main(String[] args) {
        create_database_connection("NaturalLanguage");
        String[] options = {"Random CV", "Input ID"};
        while(true) {
            int choice = Ui.Menu(options);
            switch(choice) {
                case 1:
                    // pull a random CV with id
                    getRandomCV();
                  break;
                case 2:
                    String selection = Ui.input("Enter CV ID (1-2400: ");
                    break;
            }
        }


    }

}