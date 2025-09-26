package classes.jobs;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Post extends _id_class {
  public static final String tableName = "posts";
  public static final String[] columns = {"posting_date", "preference_id",
      "experience_min_years", "experience_max_years", "qualification_id",
      "salary_minimum", "salary_maximum",
      "city_id", "work_type_id", "role_id", "portal_id", "company_id"};
  private final Date posting_date;
  private final int preference_id, experience_min_years, experience_max_years,
      qualification_id, salary_minimum, salary_maximum,
      city_id, work_type_id, role_id, portal_id, company_id;

  public Post(Connection conn, Date posting_date, int preference_id,
              int experience_min_years,
              int experience_max_years,
              int qualification_id, int salary_minimum, int salary_maximum,
              int city_id,
              int work_type_id, int role_id, int portal_id,
              int company_id) {
    super(conn, tableName, columns, new String[]{posting_date.toString(),
        Integer.toString(preference_id),
        Integer.toString(experience_min_years),
        Integer.toString(experience_max_years),
        Integer.toString(qualification_id),
        Integer.toString(salary_minimum),
        Integer.toString(salary_maximum),
        Integer.toString(city_id),
        Integer.toString(work_type_id),
        Integer.toString(role_id),
        Integer.toString(portal_id),
        Integer.toString(company_id)}, SqlEnums.INSERT);
    this.posting_date = posting_date;
    this.preference_id = preference_id;
    this.experience_min_years = experience_min_years;
    this.experience_max_years = experience_max_years;
    this.qualification_id = qualification_id;
    this.salary_minimum = salary_minimum;
    this.salary_maximum = salary_maximum;
    this.city_id = city_id;
    this.work_type_id = work_type_id;
    this.role_id = role_id;
    this.portal_id = portal_id;
    this.company_id = company_id;
  }

  public Post(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.posting_date = Date.valueOf(columnData[1]);
    this.preference_id = Integer.parseInt(columnData[2]);
    this.experience_min_years = Integer.parseInt(columnData[3]);
    this.experience_max_years = Integer.parseInt(columnData[4]);
    this.qualification_id = Integer.parseInt(columnData[5]);
    this.salary_minimum = Integer.parseInt(columnData[6]);
    this.salary_maximum = Integer.parseInt(columnData[7]);
    this.city_id = Integer.parseInt(columnData[8]);
    this.work_type_id = Integer.parseInt(columnData[9]);
    this.role_id = Integer.parseInt(columnData[10]);
    this.portal_id = Integer.parseInt(columnData[11]);
    this.company_id = Integer.parseInt(columnData[12]);
  }

  public r_Post initialize(Connection conn) {
    Preference preference = new Preference(conn,preference_id);
    Range experience = new Range(experience_min_years,experience_max_years);
    Qualification qualification = new Qualification(conn,qualification_id);
    Range salary = new Range(salary_minimum, salary_maximum);
    City city = new City(conn, city_id);
    WorkType workType = new WorkType(conn, work_type_id);
    Role role = new Role(conn, role_id);
    Portal portal = new Portal(conn,portal_id);
    Company company = new Company(conn,company_id);
    return new r_Post(this.getId(),this.posting_date,preference,experience,
        qualification,
        salary,city,
        workType,role,portal,company);
  }

  public Date getPosting_date() {
    return posting_date;
  }

  public int getPreference_id() {
    return preference_id;
  }

  public int getExperienceMin() {
    return experience_min_years;
  }

  public int getExperienceMax() {
    return experience_max_years;
  }

  public int getQualification_id() {
    return qualification_id;
  }


  public int getSalary_minimum() {
    return salary_minimum;
  }

  public int getSalary_maximum() {
    return salary_maximum;
  }

  public int getCity_id() {
    return this.city_id;
  }

  public int getWork_type_id() {
    return work_type_id;
  }

  public int getRole_id() {
    return role_id;
  }

  public int getPortal_id() {
    return portal_id;
  }

  public int getCompany_id() {
    return company_id;
  }


  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
        create table if not exists posts (
            id serial primary key,
            posting_date date,
            preference_id int not null,
            experience_min_years int,
            experience_max_years int,
            qualification_id int not null,
            salary_minimum int,
            salary_maximum int,
            city_id int not null,
            work_type_id int not null,
            role_id int not null,
            portal_id int not null,
            company_id int not null,
            foreign key (preference_id) references post_preferences(id),
            foreign key (qualification_id) references qualifications(id),
            foreign key (city_id) references cities(id),
            foreign key (work_type_id) references work_types(id),
            foreign key (role_id) references roles(id),
            foreign key (portal_id) references portals(id),
            foreign key (company_id) references companies(id)
        );
""");
  }
}
