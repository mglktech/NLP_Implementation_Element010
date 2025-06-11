package classes.jobs;

import classes.PostgreSQL_JDBC;
import classes.Ui;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Statement;

interface SqlInitializable {
  int getId();

  String getTableName();

  String[] getColumns();
}

// country
public class Job extends _id_class {
  public static final String tableName = "jobs";
  public static final String[] columns = {"title_id", "role_id", "skills",
      "responsibilities", "description"};
  private final int title_id;
  private final int role_id;
  private final String skills;
  private final String responsibilities;
  private final String description;

  public Job(Connection conn, int title_id, int role_id, String skills,
             String responsibilities, String description) {
    super(conn, tableName, columns, new String[]{Integer.toString(title_id),
        Integer.toString(role_id), skills, responsibilities, description});
    this.title_id = title_id;
    this.role_id = role_id;
    this.skills = skills;
    this.responsibilities = responsibilities;
    this.description = description;
  }

  public Job(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.title_id = Integer.parseInt(columnData[1]);
    this.role_id = Integer.parseInt(columnData[2]);
    this.skills = columnData[3];
    this.responsibilities = columnData[4];
    this.description = columnData[5];
  }

  public int getTitleId() {
    return title_id;
  }

  public int getRoleId() {
    return role_id;
  }

  public String getSkills() {
    return skills;
  }

  public String getResponsibilities() {
    return responsibilities;
  }

  public String getDescription() {
    return description;
  }

}

