package classes.jobs;

import classes.base._id_class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Profile extends _id_class {
  public static final String tableName = "profiles";
  public static final String[] columns = {"company_id", "sector_id",
      "industry_id", "country_id", "state", "zip", "website", "ticker", "ceo"};
  private final int company_id;
  private final int sector_id;
  private final int industry_id;
  private final int country_id;
  private final String state;
  private final String zip;
  private final String website;
  private final String ticker;
  private final String ceo;

  public Profile(Connection conn, int company_id, int sector_id, int industry_id
      , int country_id
      , String state, String zip, String website, String ticker, String ceo) {
    super(conn, tableName, columns, new String[]{Integer.toString(company_id),
        Integer.toString(sector_id), Integer.toString(industry_id),
        Integer.toString(country_id), state, zip, website, ticker, ceo}, SqlEnums.INSERT);
    this.company_id = company_id;
    this.sector_id = sector_id;
    this.industry_id = industry_id;
    this.country_id = country_id;
    this.state = state;
    this.zip = zip;
    this.website = website;
    this.ticker = ticker;
    this.ceo = ceo;
  }

  public Profile(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.company_id = Integer.parseInt(columnData[0]);
    this.sector_id = Integer.parseInt(columnData[1]);
    this.industry_id = Integer.parseInt(columnData[2]);
    this.country_id = Integer.parseInt(columnData[3]);
    this.state = columnData[4];
    this.zip = columnData[5];
    this.website = columnData[6];
    this.ticker = columnData[7];
    this.ceo = columnData[8];
  }

  public int getCompany_id() {
    return company_id;
  }

  public int getSector_id() {
    return sector_id;
  }

  public int getIndustry_id() {
    return industry_id;
  }

  public int getCountry_id() {
    return country_id;
  }

  public String getState() {
    return state;
  }

  public String getZip() {
    return zip;
  }

  public String getWebsite() {
    return website;
  }

  public String getTicker() {
    return ticker;
  }

  public String getCeo() {
    return ceo;
  }

  @Override
  public PreparedStatement createTable(Connection conn) throws SQLException {
    return conn.prepareStatement("""
    create table if not exists profiles (
        id serial primary key,
        company_id int not null,
        sector_id int not null,
        industry_id int not null,
        country_id int not null,
        state varchar(200) not null,
        zip varchar(50) not null,
        website text not null,
        ticker varchar(50) not null,
        ceo varchar(255)
    );
""");
  }
}
