package classes;

import classes.jobs.SqlEnums;
import classes.jobs.SqlStatements;
import classes.jobs._id_class;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.Reader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// https://www.kaggle.com/datasets/ravindrasinghrana/job-description-dataset?resource=download
// The following class is a copy of the descriptions for each column in the dataset, copied directly from the Data Card.
// This is the work of Ravender Singh Rana used under the License CC0: Public Domain
public class JobDescription extends _id_class {
  public static final String tableName = "job_descriptions";
  public static final String[] columns = {"job_id", "experience",
      "qualifications", "salary_range", "location", "country", "latitude",
      "longitude", "work_type", "company_size", "job_posting_date",
      "preference", "contact_person", "contact", "job_title", "role",
      "job_portal", "job_description", "benefits", "skills",
      "responsibilities", "company_name", "company_profile"};
  public String job_id; // A unique identifier for each job posting.
  public String experience; // The required or preferred years of experience for the job.
  public String qualifications; // The educational qualifications needed for the job.
  public String salary_range; // The range of salaries or compensation offered for the position.
  public String location; // The city or area where the job is located.
  public String country; // The country where the job is located.
  public String latitude; // The latitude coordinate of the job location.
  public String longitude; // The longitude coordinate of the job location.
  public String work_type; // The type of employment (e.g., full-time, part-time, contract).
  public String company_size; // The approximate size or scale of the hiring company.
  public String job_posting_date; // The date when the job posting was made public.
  public String preference; // Special preferences or requirements for applicants (e.g., Only Male or Only Female, or Both)
  public String contact_person; // The name of the contact person or recruiter for the job.
  public String contact; // Contact information for job inquiries.
  public String job_title; // The job title or position being advertised.
  public String role; // The role or category of the job (e.g., software developer, marketing manager).
  public String job_portal; // The platform or website where the job was posted.
  public String job_description; // A detailed description of the job responsibilities and requirements.
  public String benefits; // Information about benefits offered with the job (e.g., health insurance, retirement plans).
  public String skills; // The skills or qualifications required for the job.
  public String responsibilities; // Specific responsibilities and duties associated with the job.
  public String company_name; // The name of the hiring company.
  public String company_profile; // A brief overview of the company's background and mission.
  // we probably won't be using all of these in our final dataset, just wanted a good base class
  public static void create_table(Connection conn) {
    try {
      PreparedStatement create_job_descriptions =
          conn.prepareStatement("""
      CREATE TABLE IF NOT EXISTS job_descriptions (
      id SERIAL PRIMARY KEY,
      job_id VARCHAR(255) NOT NULL,
      experience TEXT NOT NULL,
      qualifications TEXT NOT NULL,
      salary_range VARCHAR(255) NOT NULL,
      location VARCHAR(255) NOT NULL,
      country VARCHAR(255) NOT NULL,
      latitude VARCHAR(255) NOT NULL,
      longitude VARCHAR(255) NOT NULL,
      work_type TEXT NOT NULL,
      company_size VARCHAR(255) NOT NULL,
      job_posting_date VARCHAR(255) NOT NULL,
      preference TEXT NOT NULL,
      contact_person TEXT NOT NULL,
      contact TEXT NOT NULL,
      job_title TEXT NOT NULL,
      role TEXT NOT NULL,
      job_portal TEXT NOT NULL,
      job_description TEXT NOT NULL,
      benefits TEXT NOT NULL,
      skills TEXT NOT NULL,
      responsibilities TEXT NOT NULL,
      company_name TEXT NOT NULL,
      company_profile TEXT NOT NULL)""");
      create_job_descriptions.executeUpdate();
      create_job_descriptions.close();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
  public static String[] find(Connection conn,int id) {
    try {
      PreparedStatement p = conn.prepareStatement(
          "SELECT * FROM job_descriptions WHERE id = ?");
      p.setInt(1, id);
      ResultSet rs = p.executeQuery();
      rs.next();
      String[] row = new String[] {
          rs.getString("experience"),
          rs.getString("qualifications"),
          rs.getString("salary_range"),
          rs.getString("location"),
          rs.getString("country"),
          rs.getString("latitude"),
          rs.getString("longitude"),
          rs.getString("work_type"),
          rs.getString("company_size"),
          rs.getString("job_posting_date"),
          rs.getString("preference"),
          rs.getString("job_title"),
          rs.getString("role"),
          rs.getString("job_portal"),
          rs.getString("job_description"),
          rs.getString("benefits"),
          rs.getString("skills"),
          rs.getString("responsibilities"),
          rs.getString("company_name"),
          rs.getString("company_profile")

      };
      rs.close();

      return row;
    }
    catch(Exception e) {
      e.printStackTrace();
    }
    return null;
  }
  public static void extract_csv(Connection conn,String path) {
    Ui.reprint(true);
    try {
      //BasicIdClass.setConnection(conn);
      Reader r = new FileReader(path);
      Iterable<CSVRecord> records = CSVFormat.EXCEL.parse(r);
      List<String[]> valuesToInsert = new ArrayList<>();
      int iterCount = 0;
      int count = 0;
      for (CSVRecord record : records) {
        if(count == 0) {
          count++;
          continue; // ignore the first roq this is the header
        }
        iterCount+=1;
        //JobDescription jd = new JobDescription(record.values());
        String insertStr = SqlStatements.QueryBuilder(conn,
            SqlEnums.INSERT,JobDescription.tableName,JobDescription.columns,
            record.values());
        conn.createStatement().execute(insertStr);
        Ui.print("number "+count);
      //  valuesToInsert.add(record.values());
        count++;
      }
      //DocumentParser.insertMany(PostgreSQL_JDBC.conn,JobDescription.tableName
      //    ,JobDescription.columns,valuesToInsert.toArray(new String[0][]));
    } catch (Exception e) {
      e.printStackTrace();
    }
    Ui.reprint(false);
  }
  /**
   * The following class is a copy of the descriptions for each column in the dataset, copied directly from the
   * Data Card at https://www.kaggle.com/datasets/ravindrasinghrana/job-description-dataset. This is the work of
   * Ravender Singh Rana used under the License CC0: Public Domain
   *
   * @param data The raw string set provided by the CSV parser
   */
  public JobDescription(Connection conn,String[] data) {
    super(conn,tableName,columns,data);
    this.job_id = data[0];
    this.experience = data[1];
    this.qualifications = data[2];
    this.salary_range = data[3];
    this.location = data[4];
    this.country = data[5];
    this.latitude = data[6];
    this.longitude = data[7];
    this.work_type = data[8];
    this.company_size = data[9];
    this.job_posting_date = data[10];
    this.preference = data[11];
    this.contact_person = data[12];
    this.contact = data[13];
    this.job_title = data[14];
    this.role = data[15];
    this.job_portal = data[16];
    this.job_description = data[17];
    this.benefits = data[18];
    this.skills = data[19];
    this.responsibilities = data[20];
    this.company_name = data[21];
    this.company_profile = data[22];
    // System.out.println("Job ID: " + this.job_id + " created.");
  }
  /**
   * Print out the job description nicely.
   */
  public void print() {
    print(this.job_title,this.role,this.job_description,this.skills,
        this.responsibilities);
  }
  public static void print(String[] cols) {
    print(cols[0],cols[1],cols[2],cols[3],cols[4]);
  }
  public static void print(String job_title, String job_role,
                     String job_description, String skills, String responsibilities) {
    Ui.println(" --- Job Description ---", false);
    Ui.println("Job Title: " + job_title, false);
    Ui.println("Role: " + job_role, false);
    Ui.println("Job Description: " + job_description, false);
    Ui.println("Skills: " + skills, false);
    Ui.println("Responsibilities: " + responsibilities, false);
    Ui.println(" --- End Job Description --- ", false);
  }
}
