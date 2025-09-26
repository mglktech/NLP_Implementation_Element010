package classes.jobs;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Role extends _id_class {
  public static final String[] columns = {"title_id", "name", "skills",
      "responsibilities", "description"};
  private static final String tableName = "roles";
  private final int title_id;
  private final String name;
  private final String skills;
  private final String responsibilities;
  private final String description;

  public Role(Connection conn, int title_id, String name, String skills,
              String responsibilities, String description) {
    super(conn, tableName, columns, new String[]{Integer.toString(title_id),
        name, skills, responsibilities, description});
    this.title_id = title_id;
    this.name = name;
    this.skills = skills;
    this.responsibilities = responsibilities;
    this.description = description;
  }

  public Role(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();

    this.title_id = Integer.parseInt(columnData[1]);
    this.name = columnData[2];
    this.skills = columnData[3];
    this.responsibilities = columnData[4];
    this.description = columnData[5];
  }

  public int getTitleId() {
    return title_id;
  }

public String getTitleName() {
    Title thisTitle = new Title(this.getConnection(),getTitleId());
    return thisTitle.getData();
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

  public String getName() {
    return this.name;
  }


  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        create table if not exists roles (
            id serial primary key,
            title_id int not null,
            name text unique not null,
            skills text not null,
            responsibilities text not null,
            description text not null,
            foreign key(title_id) references titles(id)
        );
""");
  }
}
