package classes;

import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Scanner;

import static java.lang.System.exit;

/**
 * Controller for I/O to the User
 * Prints to the Console
 * Accepts Input from the Console.
 */
public class Ui {
    private static boolean reprint = false;
    private static final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss");
    private static final Scanner scanner = new Scanner(System.in);
    public static String input(String prompt) {
        Ui.print(String.format("%s: > ",prompt));
        return Ui.input();
    }
    public static String input() {
        String ln = scanner.nextLine();
        if(Objects.equals(ln, "q")) exit(0);
        return ln;
    }
    /**
     * Print a Menu to the console.
     * @param options
     * An array of strings representing your options
     * @return chosen option number
     */
    public static int Menu(String[] options) {
        int number = 0;
        Ui.println("     - MENU - ",false);
        for(String option : options) {
            number+=1;
            Ui.println(String.format("  [%d]: %s", number, option), false);
        }
        // collect an input from the user
        int result = 0;
        boolean validated = false;
        while(!validated) {
            try {
                Ui.print(String.format("Enter a Number [1 - %d] (q to quit): ", number));
                String res = Ui.input();
                if(res.isEmpty()) throw new InputMismatchException();
                result = Integer.parseInt(res);
                if(result > options.length) throw new InputMismatchException();
                if (result < 1) throw new InputMismatchException();
                validated = true;
            }
            catch(Exception e) {
                Ui.println("Invalid Number!",false);
            }
        }
        Ui.println("    - END OF MENU - ",false);
        return result;

    }

    /**
     * Return the string representation of a percentage
     * @param a the first number
     * @param b the second number
     * @return String formatted percentage rounded to 2 decimal places
     */
    public static String percent(double a, double b) {
        double pc = (a/b)*100;
        return String.format("%.2f%%",pc);
    }

    /**
     * Print a line of text to the console with a timestamp attached.
     * @param text the text you want to display
     */
    public static void println(CharSequence text) {
        println(text,true);
    }
    /**
     * Print a line of text to the console with the option of including a timestamp
     * @param text The text you want to display
     * @param timestamp boolean for including the timestamp
     */
    public static void println(CharSequence text, boolean timestamp) {
        if(timestamp) {
            System.out.println("["+java.time.LocalDateTime.now().format(dateTimeFormat)+"] "+text);
        }
        else {
            System.out.println(text);
        }

    }

    /**
     * turns in-line printing on or off. Set this before and after in-line printing.
     * @param io the value to set reprint to (true/false)
     */
    public static void reprint(boolean io) {
        Ui.print("\r\n");
        reprint = io;
    }

    /**
     * Print a sequence of characers to the console with a counter
     * @param text the CharSequence to print
     * @param count the nominator for the percentage
     * @param max the denominator for the percentage
     */
    public static void print(CharSequence text, double count, double max) {
        String str = String.format("[%s] %s",percent(count,max), text);
        Ui.print(str);
    }

    /**
     * Print a line of text to the console.
     * if reprint is enabled, print will return reprint instead.
     * @param text the sequence of characters you would like to print
     */
    public static void print(CharSequence text) {
        if(reprint) {
            Ui.print_reprint(text);
            return;
        }
        System.out.print(text);
    }

    /**
     * An in-line alternative to print
     * @param text the sequence of characters you would like to print
     */
    private static void print_reprint(CharSequence text) {
        System.out.print("\r"+text+"        ");
    }
}
