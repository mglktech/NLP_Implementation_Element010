package classes.natural_language;

import java.time.Instant;

public class ProgressBar {
  private static Instant lastSecond =  Instant.ofEpochSecond(0);
  private static int lastNominator = 0;
  private static int ips = 0;
  // ▏1
  // ▎2
  // ▍3
  // ▌4
  // ▋5
  // ▊6
  // ▉7
  // █8
  // each column can be divided into 8 parts
  // ████████████████████ width = 20
  private static Character column(double split) {
    int eighth = (int) Math.floor(split * 8); // split will be between 0 and 1

    return switch (eighth) {
      case 0 -> ' ';
      case 1 -> '▏';
      case 2 -> '▎';
      case 3 -> '▍';
      case 4 -> '▌';
      case 5 -> '▋';
      case 6 -> '▊';
      case 7 -> '▉';
      case 8 -> '█';
      default -> null;
    };
  }
  public static int ips(int nominator) {

    Instant i =  Instant.now();
    if(i.isAfter(lastSecond.plusSeconds(1))) {
      lastSecond = i;
      ips = nominator - lastNominator;
      lastNominator = nominator;
    }
    // items per second
    return ips;
  }
  public static String make(int nominator,int denominator) {
    double percent = (double) nominator / denominator;
    int ips = ips(nominator);
    int width = 20;
    StringBuilder sb = new StringBuilder(make(percent,width));
    sb.append(" ("+ips+" ips)");
    return sb.toString();
  }

  /**
   * Make a percentage bar with the given variables
   *
   * @param percentage 0-100%
   * @param width      - recommended width 20
   * @return a String containing the Progress Bar
   */


  public static String make(double percentage, int width) {
    // 20 cols reps 100%
    // percentage 44.5
    // 20 * 0.445 = 8.9
    // so 8 bars will be filled as 1, another will be filled as 0.9
    double leftover = percentage * width;
    StringBuilder result = new StringBuilder(width);
    result.append("|");
    while (width > 0) {
      if (leftover > 0) {
        if (leftover > 1) {
          result.append(column(1));
        } else {
          result.append(column(leftover));
        }

        leftover -= 1;
      } else {
        result.append(" ");
      }
      width--;

    }
    result.append("|");
    // for percent to show
    result.append(String.format("%.2f", percentage * 100)).append(
        "%");
    return result.toString();
  }
}
