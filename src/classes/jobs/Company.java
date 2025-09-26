package classes.jobs;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Company extends _id_class {
  public static final String tableName = "companies";
  public static final String[] columns = {"name"};
  private final String name;

  public Company(Connection conn, String name) {
    super(conn, tableName, columns, new String[]{name});
    this.name = name;

  }

  public Company(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.name = columnData[1];

  }
  public String toString() {
    return this.name;
  }

  public String getName() {
    return name;
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""

            create table if not exists companies (
        id serial primary key,
        name text unique not null
            );""");
  }
  public PreparedStatement createIndexes(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        CREATE INDEX IF NOT EXISTS companies_data_idx
            ON public.companies USING btree
                (name COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
            WITH (deduplicate_items=True)
            TABLESPACE pg_default;
    """);
  }
}
