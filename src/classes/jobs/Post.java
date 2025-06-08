package classes.jobs;

import java.sql.Connection;
import java.sql.Date;

public class Post extends _id_class{
  public static final String tableName = "posts";
  public static final String[] columns = {"posting_date","preference_id",
      "experience_id","qualification_id","salary_id","location_id",
      "coordinate_id","work_type_id","role_id","portal_id","company_id"};
  private final Date posting_date;
  private final int preference_id, experience_id,qualification_id,salary_id,
      location_id,coordinate_id,work_type_id,role_id,portal_id,company_id;

  public Post(Connection conn, Date posting_date, int preference_id,
              int experience_id,
              int qualification_id, int salary_id, int location_id,
              int coordinate_id, int work_type_id, int role_id, int portal_id,
              int company_id) {
    super(conn,tableName,columns,new String[]{posting_date.toString(),
        Integer.toString(preference_id),Integer.toString(experience_id),
        Integer.toString(qualification_id),Integer.toString(salary_id),
        Integer.toString(location_id),Integer.toString(coordinate_id),
        Integer.toString(work_type_id),Integer.toString(role_id),
        Integer.toString(portal_id),Integer.toString(company_id)});
    this.posting_date = posting_date;
    this.preference_id = preference_id;
    this.experience_id = experience_id;
    this.qualification_id = qualification_id;
    this.salary_id = salary_id;
    this.location_id = location_id;
    this.coordinate_id = coordinate_id;
    this.work_type_id = work_type_id;
    this.role_id = role_id;
    this.portal_id = portal_id;
    this.company_id = company_id;
  }
  public Post(Connection conn,int id) {
    super(conn,id,tableName,columns);
    String[] columnData = this.getColumn_data();
    this.posting_date = Date.valueOf(columnData[1]);
    this.preference_id = Integer.parseInt(columnData[2]);
    this.experience_id = Integer.parseInt(columnData[3]);
    this.qualification_id = Integer.parseInt(columnData[4]);
    this.salary_id = Integer.parseInt(columnData[5]);
    this.location_id = Integer.parseInt(columnData[6]);
    this.coordinate_id = Integer.parseInt(columnData[7]);
    this.work_type_id = Integer.parseInt(columnData[8]);
    this.role_id = Integer.parseInt(columnData[9]);
    this.portal_id = Integer.parseInt(columnData[10]);
    this.company_id = Integer.parseInt(columnData[11]);
  }

  public Date getPosting_date() {
    return posting_date;
  }

  public int getPreference_id() {
    return preference_id;
  }

  public int getExperience_id() {
    return experience_id;
  }

  public int getQualification_id() {
    return qualification_id;
  }

  public int getSalary_id() {
    return salary_id;
  }

  public int getLocation_id() {
    return location_id;
  }

  public int getCoordinate_id() {
    return coordinate_id;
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

  public void print() {
  }

}
