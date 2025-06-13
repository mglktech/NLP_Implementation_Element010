package classes;

import classes.jobs.SqlStatements;
import classes.jobs._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Lemma extends _data_class {
  public static final String tableName = "lemmas";


  public Lemma(Connection conn, String data) {
    super(conn,Lemma.tableName, data);
  }
  public Lemma(Connection conn, int id) {
    super(conn,id,tableName);
  }// doesn't need column names, it's based on the _data_class
  public static PreparedStatement createIndex(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE INDEX IF NOT EXISTS idx_lemma_data
            ON public.lemmas USING hash
            (data COLLATE pg_catalog."C" text_pattern_ops)
            TABLESPACE pg_default;
""");
  }
  public static PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
         CREATE TABLE IF NOT EXISTS lemmas (
        id SERIAL,
        data varchar(255) UNIQUE NOT NULL,
        PRIMARY KEY (id));
""");
  }
}
