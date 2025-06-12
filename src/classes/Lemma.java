package classes;

import classes.jobs._data_class;

import java.sql.Connection;

public class Lemma extends _data_class {
  public static final String tableName = "lemmas";

  public Lemma(Connection conn, String data) {
    super(conn,Lemma.tableName, data);
  }
  public Lemma(Connection conn, int id) {
    super(conn,id,tableName);
  }
}
