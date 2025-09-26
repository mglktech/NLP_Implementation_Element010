package classes.natural_language;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Token extends _data_class {
  public static final String tableName = "tokens";

  public Token(Connection conn, String data) {
    super(conn,Token.tableName, data);

  }
  public Token(Connection conn, int id) {
    super(conn,id,tableName);
  }

  @Override
  public PreparedStatement createIndex(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE INDEX IF NOT EXISTS idx_token_data
            ON public.tokens USING hash
            (data COLLATE pg_catalog."C" text_pattern_ops)
            TABLESPACE pg_default;
""");
  }
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    CREATE TABLE IF NOT EXISTS tokens (
        id SERIAL,
        data varchar(255) UNIQUE NOT NULL,
        PRIMARY KEY (id));
    
    """);
  }

}
