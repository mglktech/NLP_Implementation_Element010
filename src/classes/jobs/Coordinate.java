package classes.jobs;

import java.sql.Connection;

public class Coordinate extends _id_class {
  public static final String tableName = "coordinates";
  public static final String[] columns = {"latitude", "longitude"};
  private final double latitude;
  private final double longitude;

  public Coordinate(Connection conn, double latitude, double longitude) {
    super(conn, tableName, columns, new String[]{Double.toString(latitude),
        Double.toString(longitude)});
    this.latitude = latitude;
    this.longitude = longitude;
  }

  public Coordinate(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.latitude = Double.parseDouble(columnData[0]);
    this.longitude = Double.parseDouble(columnData[1]);
  }

  public double getLatitude() {
    return latitude;
  }

  public double getLongitude() {
    return longitude;
  }
}
