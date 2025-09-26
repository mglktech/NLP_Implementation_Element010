package classes.base;

import classes.natural_language.ProgressBar;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Scanner;

import static java.lang.System.exit;
  // create a Canvas for this connection on the database
  // for testing the class



/**
 * Controller for I/O to the User
 * Prints to the Console
 * Accepts Input from the Console.
 */
public class Ui {
  public static class Fansi {
    // Regular text colors
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    // Bright text colors
    public static final String BRIGHT_BLACK = "\u001B[30;1m";
    public static final String BRIGHT_RED = "\u001B[31;1m";
    public static final String BRIGHT_GREEN = "\u001B[32;1m";
    public static final String BRIGHT_YELLOW = "\u001B[33;1m";
    public static final String BRIGHT_BLUE = "\u001B[34;1m";
    public static final String BRIGHT_MAGENTA = "\u001B[35;1m";
    public static final String BRIGHT_CYAN = "\u001B[36;1m";
    public static final String BRIGHT_WHITE = "\u001B[37;1m";

    // Background colors
    public static final String BACKGROUND_BLACK = "\u001B[40m";
    public static final String BACKGROUND_RED = "\u001B[41m";
    public static final String BACKGROUND_GREEN = "\u001B[42m";
    public static final String BACKGROUND_YELLOW = "\u001B[43m";
    public static final String BACKGROUND_BLUE = "\u001B[44m";
    public static final String BACKGROUND_MAGENTA = "\u001B[45m";
    public static final String BACKGROUND_CYAN = "\u001B[46m";
    public static final String BACKGROUND_WHITE = "\u001B[47m";

    // Bright background colors
    public static final String BRIGHT_BACKGROUND_BLACK = "\u001B[40;1m";
    public static final String BRIGHT_BACKGROUND_RED = "\u001B[41;1m";
    public static final String BRIGHT_BACKGROUND_GREEN = "\u001B[42;1m";
    public static final String BRIGHT_BACKGROUND_YELLOW = "\u001B[43;1m";
    public static final String BRIGHT_BACKGROUND_BLUE = "\u001B[44;1m";
    public static final String BRIGHT_BACKGROUND_MAGENTA = "\u001B[45;1m";
    public static final String BRIGHT_BACKGROUND_CYAN = "\u001B[46;1m";
    public static final String BRIGHT_BACKGROUND_WHITE = "\u001B[47;1m";
  }
  public static class ProgressBar {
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
      sb.append(String.format(" (%d ips)",ips));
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
  private static final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss");
  private static final Scanner scanner = new Scanner(System.in);
  private static boolean reprint = false;
  private static final String colorDateTime = Fansi.YELLOW;

  public static String input(String prompt) {
    Ui.print(prompt);
    return Ui.input();
  }

  public static String input() {
    String ln = scanner.nextLine();
    if (Objects.equals(ln, "q")) exit(0);
    return ln;
  }
  public static Integer inputInt() {
    return Ui.inputInt("");
  }
  public static Integer inputInt(String prompt) {
    Ui.print(prompt);
    boolean validated = false;
    int output = -1;
    while (!validated) {
      try {
        output = Integer.parseInt(Ui.input(prompt));
        validated = true;
      } catch (NumberFormatException e) {
        Ui.print("Invalid input! Try again: ", Fansi.RED);
      }
    }
    return output;
  }
  public static void printMenu(String[] options) {
    printMenu(options,-1);
  }
  public static void printMenu(String[] options, int selected) {
    int number = 0;
    for(String option : options) {
      number+=1;
      if(number == selected) {
        Ui.printlnInverted(String.format("[%d]: %s", number, option));
      }
      else {
        Ui.println(String.format("[%d]: %s", number, option),false);
      }

    }
  }


  /**
   * Print a Menu to the console.
   *
   * @param options An array of strings representing your options
   * @return chosen option number
   */
  public static int Menu(String[] options) {
    printMenu(options);
    // collect an input from the user
    int result = -1;
    boolean validated = false;
    while (!validated) {
      try {
        Ui.print(String.format("Enter a Number [1 - %d] (q to quit, 0 to go " +
                "back): ",
            options.length));
        String res = Ui.input();
        if (res.isEmpty()) throw new InputMismatchException();
        result = Integer.parseInt(res);
        if (result > options.length) throw new InputMismatchException();
        if (result < 0) throw new InputMismatchException();
        validated = true;
      } catch (Exception e) {
        Ui.println("Invalid Number!", false);
      }
    }
    return result;

  }

  /**
   * Print a line of text to the console with a timestamp attached.
   *
   * @param text the text you want to display
   */
  public static void println(CharSequence text) {
    println(text, true);
  }

  /**
   * Print a line of text to the console with the option of including a timestamp
   *
   * @param text      The text you want to display
   * @param timestamp boolean for including the timestamp
   */
  public static void println(CharSequence text, boolean timestamp) {
    if(timestamp) {
      Ui.printTimestamp();
    }
    Ui.print(text + "\n");
  }
  public static void printlnInverted(CharSequence text) {
    Ui.printInverted(text + "\n");
  }
  public static void printInverted(CharSequence text) {
    Ui.print(text, Fansi.BLACK, Fansi.BRIGHT_BACKGROUND_WHITE);
  }

  /**
   * turns in-line printing on or off. Set this before and after in-line printing.
   *
   * @param io the value to set reprint to (true/false)
   */
  public static void reprint(boolean io) {
    Ui.print("\r\n");
    reprint = io;
  }

  public static void print(CharSequence text, String textColor) {
    Ui.print(text,textColor,"");
  }
  public static void print(CharSequence text, String textColor, String bgColor) {
    if(reprint) {
      System.out.print("\r"+bgColor+textColor+text+ Fansi.RESET);
      return;
    }
    String s = bgColor+textColor+text+ Fansi.RESET;
    //Ui.bufferSize += s.length();
    System.out.print(s);
  }

  /**
   * Print a sequence of characers to the console with a counter
   *
   * @param text  the CharSequence to print
   * @param count the nominator for the percentage
   * @param max   the denominator for the percentage
   */
  public static void print(CharSequence text, double count, double max,
                           int width) {
    // Print text with progress bar
    String pgBar = ProgressBar.make(count / max, width);
    String str = String.format("%s %s", pgBar, text);
    Ui.print(str);
  }

  /**
   * Print a line of text to the console.
   * if reprint is enabled, print will return reprint instead.
   *
   * @param text the sequence of characters you would like to print
   */
  public static void print(CharSequence text) {
    if (reprint) {
      Ui.print_reprint(text);
      return;
    }
    System.out.print(text);
  }

  /**
   * An in-line alternative to print
   *
   * @param text the sequence of characters you would like to print
   */
  private static void print_reprint(CharSequence text) {
    System.out.print("\r\b\r" + text);
  }

  private static void printTimestamp() {
    Ui.print(colorDateTime + "["+java.time.LocalDateTime.now().format(dateTimeFormat)+"] " + Fansi.RESET);

  }

}
