package classes;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;



record r_Archive (int id,String name, String path) {}

record r_Document(int id, String file_path, r_Archive archive) {}

record r_Sentence(int id, r_Document document, int order) {}

record r_SentenceWordIndex(int id, r_Sentence sentence, r_Word word,
                           int order) {}

record r_Word(int id, r_Token token, r_POS pos, r_Lemma lemma,
              r_NERTag nerTag) {}

record r_Token(int id, String data) {}

record r_POS(int id, String data) {}

record r_Lemma(int id, String data) {}

record r_NERTag(int id, String data) {}

// use records to push updates to the database?


public class PostgreSQL_JDBC {
  // Constructor implementation https://www.tutorialspoint.com/postgresql/postgresql_java.htm
  private Connection conn = null;
  private static final String driverName = "org.postgresql.Driver";
  private final String url;
  private final String username;
  private final String password;

  private static void handleError(Exception e) {
    e.printStackTrace();
    System.exit(0);
  }

  public void createTables() {
    // one and only goal to create all necessary tables
      String create_Archives =  """
        CREATE TABLE IF NOT EXISTS Archives (
        ArchiveID SERIAL,
        ArchiveName varchar(255) NOT NULL,
        ArchivePath varchar(255) NOT NULL,
        PRIMARY KEY (ArchiveID));""";
      String create_Documents = """
          CREATE TABLE IF NOT EXISTS Documents (
          DocumentID SERIAL,
          DocumentFilepath varchar(255) NOT NULL,
          DocumentArchiveID int NOT NULL,
          PRIMARY KEY (DocumentID),
          FOREIGN KEY (DocumentArchiveID) REFERENCES Archives(ArchiveID));""";
      String create_Sentences = """
          CREATE TABLE IF NOT EXISTS Sentences (
          SentenceID SERIAL,
          SentenceDocumentID int NOT NULL,
          SentenceOrder int NOT NULL,
          PRIMARY KEY (SentenceID),
          FOREIGN KEY (SentenceDocumentID) REFERENCES Documents(DocumentID));""";
      String create_Tokens = """
          CREATE TABLE IF NOT EXISTS Tokens (
          TokenID SERIAL,
          TokenData varchar(255) NOT NULL,
          PRIMARY KEY (TokenID));
          """;
      String create_POSTags = """
          CREATE TABLE IF NOT EXISTS POSTags (
          POSTagID SERIAL,
          POSTagData varchar(255) NOT NULL,
          PRIMARY KEY (POSTagID));
          """;
      String create_Lemmas = """
          CREATE TABLE IF NOT EXISTS Lemmas (
          LemmaID SERIAL,
          LemmaData varchar(255) NOT NULL,
          PRIMARY KEY (LemmaID));
          """;
      String create_NERTags = """
          CREATE TABLE IF NOT EXISTS NERTags (
          NERTagID SERIAL,
          NERTagData varchar(255) NOT NULL,
          PRIMARY KEY (NERTagID));
          """;
      String create_Words = """
          CREATE TABLE IF NOT EXISTS Words (
          WordID SERIAL,
          WordTokenID int NOT NULL,
          WordPOSTagID int NOT NULL,
          WordLemmaID int NOT NULL,
          WordNERTagID int NOT NULL,
          PRIMARY KEY (WordID),
          FOREIGN KEY (WordTokenID) REFERENCES Tokens(TokenID),
          FOREIGN KEY (WordPOSTagID) REFERENCES Postags(PostagID),
          FOREIGN KEY (WordLemmaID) REFERENCES Lemmas(LemmaID),
          FOREIGN KEY (WordNERTagID) REFERENCES NERTags(NERTagID));""";
      String create_Index = """
          CREATE TABLE IF NOT EXISTS index (
          IndexID SERIAL,
          IndexSentenceID int NOT NULL,
          IndexWordID int NOT NULL,
          indexOrder int NOT NULL,
          PRIMARY KEY (IndexID),
          FOREIGN KEY (IndexSentenceID) REFERENCES Sentences(SentenceID),
          FOREIGN KEY (IndexWordID) REFERENCES Words(WordID));""";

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
          create_Index
      };
//      for(String table : PrimaryTables) {
//        this.execUpdate(table);
//      }
//      for(String table : SecondaryTables) {
//        this.execUpdate(table);
//      }
//      for(String table : TertiaryTables) {
//        this.execUpdate(table);
//      }
//      for(String table : LevelFourTables) {
//        this.execUpdate(table);
//      }

      // Loop and execute commands from each set
  }
  private void execUpdate(String sql) {
    assert this.conn != null;
    try {
      this.connect();
      Statement s = this.conn.createStatement();
      s.executeUpdate(sql);
      s.close();
      this.disconnect();
    }
    catch (Exception e) {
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
  public static void main(String[] args) {
    // test stuff org.postgresql.Driver
    // conn: jdbc:postgresql://localhost:5432/NaturalLanguage
    // user: JavaApp
    // pass: 0000
    PostgreSQL_JDBC db = new PostgreSQL_JDBC("jdbc:postgresql" +
        "://localhost:5432/NaturalLanguage",
        "JavaApp","0000");
    //db.createTables(); // maybe a detector for the correct tables in the db?

  }


}

