package classes;

import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;


public class PostgreSQL_JDBC {
  private static final String driverName = "org.postgresql.Driver";
  // Constructor implementation https://www.tutorialspoint.com/postgresql/postgresql_java.htm
  public static Connection conn = null;
  private static Hashtable<String, String[]> cache;
  private final String url;
  private final String username;
  private final String password;

  public PostgreSQL_JDBC(String url, String username, String password) {
    // prepare JDBC connection
    this.url = url;
    this.username = username;
    this.password = password;
  }

  private static void handleError(Exception e) {
    e.printStackTrace();
    System.exit(0);
  }

  private static void execUpdate(Connection conn, PreparedStatement stmt) {
    try {
//      PreparedStatement stmt = conn.prepareStatement(sql);
//      PreparedStatement st = conn.prepareStatement("INSERT INTO mytable (columnfoo) VALUES (?)");
//      st.setObject(1, localDate);
      String _stmt = stmt.toString();
      Statement s = conn.createStatement();
      s.executeUpdate(_stmt);
      stmt.close();
    } catch (SQLException e) {
      System.out.println(stmt);
      handleError(e);
    }
  }

  public static void execQuery(Connection conn, PreparedStatement stmt) {
    try {
      String _stmt = stmt.toString();
      Statement s = conn.createStatement();
      s.executeUpdate(_stmt);
      stmt.close();
    } catch (SQLException e) {
      System.out.println(stmt);
      handleError(e);
    }
  }

  public static void testQueryBuilder(Connection conn) {
    String table = "tokens";
    String[] columns = {"data", "sus", "there", "are", "more", "fields"};
    String[] data = {"tokenDataHere", "six", "row's", "of", "data", "here"};
    String res = SqlStatements.QueryBuilder(conn, SqlEnums.SELECT, table, columns,
        data);
    System.out.println(res);
  }

  public static void main_program() {
    PostgreSQL_JDBC db = new PostgreSQL_JDBC("jdbc:postgresql" +
        "://localhost:5432/NaturalLanguage",
        "JavaApp", "0000");
    try {
      db.connect();
      System.out.println("Connected to PostgreSQL");
      db.createTables(conn);
      BasicIdClass.setConnection(conn);
    } catch (Exception e) {
      // db could not connect
      Ui.println("Could not connect to database. Exiting");
      System.exit(404);
    }
    //Archive archive = new Archive("CV_Corpus","./src/archives/archive" +
    //    ".zip");


    try {
      db.disconnect();
    } catch (Exception e) {
      // could not disconnect
      Ui.println("Could not disconnect from database. Exiting");
      System.exit(404);
    }
  }

  public static void main(String[] args) throws SQLException {
    main_program();
  }

  public void createTables(Connection conn) throws SQLException {
    // one and only goal to create all necessary tables
    String delete_existing = """
        DROP TABLE IF EXISTS archives, documents, sentences, words, index, tokens, lemmas, postags, nertags CASCADE;""";
    String create_Archives = """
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
        create_Tokens, create_POSTags, create_Lemmas, create_NERTags, create_Archives
    };
    String[] SecondaryTables = { // Primary foreign keys required
        create_Documents, create_Words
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

    for (String table : PrimaryTables) {
      ps = conn.prepareStatement(table);
      execUpdate(conn, ps);
    }
    for (String table : SecondaryTables) {
      ps = conn.prepareStatement(table);
      execUpdate(conn, ps);
    }
    for (String table : TertiaryTables) {
      ps = conn.prepareStatement(table);
      execUpdate(conn, ps);
    }
    for (String table : LevelFourTables) {
      ps = conn.prepareStatement(table);
      execUpdate(conn, ps);
    }

    // Loop and execute commands from each set
  }

  public void connect() throws ClassNotFoundException, SQLException {
    assert conn == null; // Don't try to overwrite existing connection
    assert url != null;
    assert username != null;
    assert password != null;
    Class.forName(PostgreSQL_JDBC.driverName);
    conn = DriverManager.getConnection(this.url, this.username, this.password);
  }

  public void disconnect() throws SQLException {
    assert conn != null;
    conn.close();
  }


}

