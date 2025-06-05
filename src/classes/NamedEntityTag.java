package classes;

import classes.jobs.SqlStatements;

public class NamedEntityTag extends BasicDataClass implements SqlStatements {
  public static final String tableName = "nertags";

  NamedEntityTag(String data) {
    super(NamedEntityTag.tableName, NamedEntityTag.columns, data);
  }
}
