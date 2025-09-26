package classes.jobs;

import classes.base._data_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Country extends _data_class {
  private static final String tableName = "countries";

  public Country(Connection conn, String country_name) {
    super(conn, tableName, country_name);

  }

  public Country(Connection conn, int id) {
    super(conn, id, tableName);
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists countries (
        id serial primary key,
        data varchar(255) unique not null
    );
""");
  }
  public PreparedStatement createIndex(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        CREATE INDEX IF NOT EXISTS countries_data_idx
            ON public.countries USING btree
                (data COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
            WITH (deduplicate_items=True)
            TABLESPACE pg_default;
""");
  }
}

