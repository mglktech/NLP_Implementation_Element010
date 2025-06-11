package classes.jobs;

import java.sql.Connection;

public class Location extends _id_class {
  public static final String tableName = "locations";
  public static final String[] columns = {"city_id", "country_id",
      "coordinate_id"};
  private final int city_id;
  private final int country_id;
  private final int coordinate_id;

  public Location(Connection conn, int city_id, int country_id,
                  int coordinate_id) {
    super(conn, tableName, columns, new String[]{String.valueOf(city_id),
        String.valueOf(country_id), String.valueOf(coordinate_id)});
    this.city_id = city_id;
    this.country_id = country_id;
    this.coordinate_id = coordinate_id;
  }

  public Location(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.city_id = Integer.parseInt(columnData[0]);
    this.country_id = Integer.parseInt(columnData[1]);
    this.coordinate_id = Integer.parseInt(columnData[2]);

  }

  public int getCityId() {
    return city_id;
  }

  public int getCountryId() {
    return country_id;
  }

  public int getCoordinateId() {
    return coordinate_id;
  }

}
