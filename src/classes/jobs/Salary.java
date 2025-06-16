package classes.jobs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Salary {
  public static int[] toMinMax(String text) {
    String first_snip = text.substring(1, text.indexOf("-") - 1);
    String second_snip = text.substring(text.indexOf("-") + 2, text.length() - 1);
    int minimum = Integer.parseInt(first_snip) * 1000;
    int maximum = Integer.parseInt(second_snip) * 1000;
    return new int[]{minimum, maximum};
  }
}
