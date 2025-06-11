package classes.jobs;

import java.sql.Connection;

public class City extends _id_class {
  public static final String tableName = "cities";
  public static final String[] columns = {"country_id", "name"};
  private final int country_id;
  private final String name;

  public City(Connection conn, int country_id, String name) {
    super(conn, tableName, columns, new String[]{String.valueOf(country_id), name});
    this.country_id = country_id;
    this.name = name;

  }

  public City(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.country_id = Integer.parseInt(columnData[1]);
    this.name = columnData[2];

  }

  public int getCountry_id() {
    return country_id;
  }

  public String getCountryName() {
    Country c = new Country(this.getConnection(),this.country_id);
    return c.getData();
  }

  public String getName() {
    return name;
  }

}
