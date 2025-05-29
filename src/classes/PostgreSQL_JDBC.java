package classes;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;


public class PostgreSQL_JDBC {
  // Constructor implementation https://www.tutorialspoint.com/postgresql/postgresql_java.htm
  private static Connection conn = null;
  private static final String driverName = "org.postgresql.Driver";
  private final String url;
  private final String username;
  private final String password;
  private static Hashtable<String, String[]> cache;
  private static void handleError(Exception e) {
    e.printStackTrace();
    System.exit(0);
  }

  public void createTables(Connection conn) throws SQLException {
    // one and only goal to create all necessary tables
    String delete_existing = """
        DROP TABLE IF EXISTS archives, documents, sentences, words, index, tokens, lemmas, postags, nertags CASCADE;""";
      String create_Archives =  """
        CREATE TABLE IF NOT EXISTS archives (
        id SERIAL,
        name varchar(255) UNIQUE NOT NULL,
        path varchar(255) NOT NULL,
        PRIMARY KEY (id));""";
      String create_Documents = """
          CREATE TABLE IF NOT EXISTS documents (
          id SERIAL,
          filepath varchar(255) NOT NULL,
          archive_id int NOT NULL,
          PRIMARY KEY (id),
          FOREIGN KEY (archive_id) REFERENCES archives(id));""";
      String create_Sentences = """
          CREATE TABLE IF NOT EXISTS sentences (
          id SERIAL,
          document_id int NOT NULL,
          document_order int NOT NULL,
          PRIMARY KEY (id),
          FOREIGN KEY (document_id) REFERENCES documents(id));""";
      String create_Tokens = """
          CREATE TABLE IF NOT EXISTS tokens (
          id SERIAL,
          data varchar(255) UNIQUE NOT NULL,
          PRIMARY KEY (id));
          """;
      String create_POSTags = """
          CREATE TABLE IF NOT EXISTS POSTags (
          id SERIAL,
          data varchar(255) UNIQUE NOT NULL,
          PRIMARY KEY (id));
          """;
      String create_Lemmas = """
          CREATE TABLE IF NOT EXISTS lemmas (
          id SERIAL,
          data varchar(255) UNIQUE NOT NULL,
          PRIMARY KEY (id));
          """;
      String create_NERTags = """
          CREATE TABLE IF NOT EXISTS nertags (
          id SERIAL,
          data varchar(255) UNIQUE,
          PRIMARY KEY (id));
          """;
      String create_Words = """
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
          );""";
      String create_Index = """
          CREATE TABLE IF NOT EXISTS index (
          id SERIAL,
          sentence_id int NOT NULL,
          word_id int NOT NULL,
          sentence_order int NOT NULL,
          PRIMARY KEY (id),
          FOREIGN KEY (sentence_id) REFERENCES sentences(id),
          FOREIGN KEY (word_id) REFERENCES words(id));""";
      String create_lemma_data_index = """
          CREATE INDEX IF NOT EXISTS idx_lemma_data
              ON public.lemmas USING hash
              (data COLLATE pg_catalog."C" text_pattern_ops)
              TABLESPACE pg_default;
          """;
      String create_token_data_index = """
          CREATE INDEX IF NOT EXISTS idx_token_data
              ON public.tokens USING hash
              (data COLLATE pg_catalog."C" text_pattern_ops)
              TABLESPACE pg_default;
          """;
      String[] PrimaryTables = { // no foreign keys
          create_Tokens,create_POSTags,create_Lemmas,create_NERTags,create_Archives
      };
      String[] SecondaryTables = { // Primary foreign keys required
              create_Documents,create_Words
          };
      String[] TertiaryTables = { // Secondary foreign keys required
        create_Sentences,
    };
      String[] LevelFourTables = {
          create_Index,
          create_token_data_index,
          create_lemma_data_index
      };

    PreparedStatement ps = conn.prepareStatement(delete_existing);
    // first, drop existing tables
    //execUpdate(conn,ps);

      for(String table : PrimaryTables) {
        ps = conn.prepareStatement(table);
        execUpdate(conn,ps);
      }
      for(String table : SecondaryTables) {
        ps = conn.prepareStatement(table);
        execUpdate(conn,ps);
      }
      for(String table : TertiaryTables) {
        ps = conn.prepareStatement(table);
        execUpdate(conn,ps);
      }
      for(String table : LevelFourTables) {
        ps = conn.prepareStatement(table);
        execUpdate(conn,ps);
      }

      // Loop and execute commands from each set
  }
  private static void execUpdate(Connection conn,PreparedStatement stmt) {
    try {
//      PreparedStatement stmt = conn.prepareStatement(sql);
//      PreparedStatement st = conn.prepareStatement("INSERT INTO mytable (columnfoo) VALUES (?)");
//      st.setObject(1, localDate);
      String _stmt = stmt.toString();
      Statement s = conn.createStatement();
      s.executeUpdate(_stmt);
      stmt.close();
    }
    catch (SQLException e) {
      System.out.println(stmt.toString());
      handleError(e);
    }
  }


  public void connect() throws ClassNotFoundException, SQLException {
    assert this.conn == null; // Don't try to overwrite existing connection
    assert url != null;
    assert username != null;
    assert password != null;
    Class.forName(PostgreSQL_JDBC.driverName);
    Connection c = DriverManager.getConnection(this.url, this.username, this.password);
    this.setConnection(c);
  }
  public void disconnect() throws SQLException {
    assert conn != null;
    this.conn.close();
  }
  public PostgreSQL_JDBC(String url, String username, String password) {
    // prepare JDBC connection
    this.url = url;
    this.username = username;
    this.password = password;
  }
  public Connection getConnection() {
    return conn;
  }
  public void setConnection(Connection conn) {
    this.conn = conn;
  }

  public static void testQueryBuilder(Connection conn) {
    String table = "tokens";
    String[] columns = {"data", "sus", "there","are","more","fields"};
    String[] data = {"tokenDataHere","six","row's","of","data","here"};
    String res = SqlStatements.QueryBuilder(conn,SqlEnums.SELECT,table,columns,
        data);
    System.out.println(res);
  }

  public static void main_program() {
    PostgreSQL_JDBC db = new PostgreSQL_JDBC("jdbc:postgresql" +
        "://localhost:5432/NaturalLanguage",
        "JavaApp","0000");
    try {
      db.connect();
      System.out.println("Connected to PostgreSQL");
      db.createTables(conn);
      BasicIdClass.setConnection(conn);
    }
    catch (Exception e) {
      // db could not connect
      Ui.println("Could not connect to database. Exiting");
      System.exit(404);
    }
    Archive archive = new Archive("CV_Corpus","./src/archives/archive" +
        ".zip");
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
    // We still have to build all the words, and link them to the sentences,
    // and to the overall documents. in order.
//    Ui.reprint(true);
//
//    for(int c = 0; c < parsedDocuments.size();c++) {
//      ParsedDocument parsedDocument = parsedDocuments.get(c);
//      String bar = ProgressBar.make((double) c / parsedDocuments.size(), 20);
//      // for each parsed document
//      Ui.print(bar + " Linking Words... ");
//      // todo: this is slow, don't mint new objects direct from sql calls
//      r_Sentence[] sentences = parsedDocument.sentences();
//      for(int k = 0; k < sentences.length; k++) {
//        // for each sentence in the document
//        String[] tokens = sentences[k].tokens();
//        String[] postags = sentences[k].postags();
//        String[] lemmas = sentences[k].lemmas();
////        String[] nertags = sentences[k].nertags();
//        Sentence s = new Sentence(parsedDocument.document(),k);
//        for(int i=0;i<tokens.length;i++) {
//          // for each token in the sentence (with index)
//          Token t = new Token(tokens[i]);
//          PartOfSpeech p = new PartOfSpeech(postags[i]);
//          Lemma l = new Lemma(lemmas[i]);
////          NamedEntityTag nt = new NamedEntityTag(nertags[i]);
//          Word w = new Word(t,p,l,null);
//          IndexValue v = new IndexValue(s,w,i);
//        }
//      }
//    }
//    Ui.reprint(false);

    try {
      db.disconnect();
    }
    catch(Exception e) {
      // could not disconnect
      Ui.println("Could not disconnect from database. Exiting");
      System.exit(404);
    }
  }

  public static void main(String[] args) throws SQLException {
    main_program();
  }


}

