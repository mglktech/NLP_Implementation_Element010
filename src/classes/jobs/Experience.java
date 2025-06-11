package classes.jobs;

import java.sql.Connection;

public class Experience extends _id_class {
  public static final String tableName = "experiences";
  public static final String[] columns = {"minimum", "maximum"};
  private final int minimum;
  private final int maximum;

  public Experience(Connection conn, int minimum, int maximum) {
    super(conn, tableName, columns, new String[]{Integer.toString(minimum),
        Integer.toString(maximum)});
    this.minimum = minimum;
    this.maximum = maximum;
  }// Write an experience initializor that can use "10-15 years" as an input

  public Experience(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    this.minimum = Integer.parseInt(columnData[0]);
    this.maximum = Integer.parseInt(columnData[1]);
  }

  public static int[] toMinMax(String text) {
    /* Examplease of experience_data
    0 to 9 Years
    3 to 9 Years
    1 to 12 Years
    0 to 8 Years
    5 to 10 Years
    1 to 13 Years
    5 to 13 Years
    4 to 15 Years

     */
    // firstly cut everything before "to"
    int index_of_to = text.indexOf(" ");
    int index_of_timeframe = text.lastIndexOf(" ");
    String first_snip = text.substring(0, index_of_to).trim();
    String second_snip =
        text.substring(index_of_to + 3, index_of_timeframe).trim();
    String third_snip = text.substring(index_of_timeframe).trim();
    // assuming all records have experience prefs listed in Years
    return new int[]{Integer.parseInt(first_snip),
        Integer.parseInt(second_snip)};
  }

  public int getMinimum() {
    return minimum;
  }

  public int getMaximum() {
    return maximum;
  }
}
