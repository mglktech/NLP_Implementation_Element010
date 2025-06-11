package classes.jobs;

import java.sql.Connection;

public class Salary extends _id_class {
  public static final String tableName = "salaries";
  public static final String[] columns = {"currency", "minimum", "maximum"};
  private char currency;
  private int minimum;
  private int maximum;

  public Salary(Connection conn, char currency, int minimum, int maximum) {
    super(conn, tableName, columns, new String[]{Character.toString(currency),
        String.valueOf(minimum),
        String.valueOf(maximum)});
    this.currency = currency;
    this.minimum = minimum;
    this.maximum = maximum;
  }

  public Salary(Connection conn, int id) {
    super(conn, id, tableName, columns);
    String[] columnData = this.getColumn_data();
    for (int i = 0; i < columns.length; i++) {
      this.currency = columnData[0].charAt(0);
      this.minimum = Integer.parseInt(columnData[1]);
      this.maximum = Integer.parseInt(columnData[2]);
    }
  }

  public static int[] toMinMax(String text) {
    String first_snip = text.substring(1, text.indexOf("-") - 1);
    String second_snip = text.substring(text.indexOf("-") + 2, text.length() - 1);
    int minimum = Integer.parseInt(first_snip) * 1000;
    int maximum = Integer.parseInt(second_snip) * 1000;
    return new int[]{minimum, maximum};
  }

  public char getCurrency() {
    return currency;
  }

  public int getMinimum() {
    return minimum;
  }

  public int getMaximum() {
    return maximum;
  }
}
