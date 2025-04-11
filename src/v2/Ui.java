package v2;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.InputMismatchException;
import java.util.Scanner;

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
        return scanner.nextLine();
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
                Ui.print(String.format("Enter a Number [1 - %d]: ", number));
                result = new Scanner(System.in).nextInt();
                if(result > options.length) throw new InputMismatchException();
                if (result < 1) throw new InputMismatchException();
                validated = true;
            }
            catch(InputMismatchException e) {
                Ui.println("    Invalid Number!",false);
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
     * Print a line of text to the console
     * @param text
     * The text you want to display
     */
    public static void println(CharSequence text) {
        println(text,true);
    }
    public static void println(CharSequence text, boolean timestamp) {
        if(timestamp) {
            System.out.println("["+java.time.LocalDateTime.now().format(dateTimeFormat)+"] "+text);
        }
        else {
            System.out.println(text);
        }

    }
    public static void reprint(boolean io) {
        Ui.print("\r\n");
        reprint = io;
    }
    public static void print(CharSequence text, double count, double max) {
        String str = String.format("[%s] %s",percent(count,max), text);
        Ui.print(str);
    }
    public static void print(CharSequence text) {
        if(reprint) {
            Ui.print_reprint(text);
            return;
        }
        System.out.print(text);
    }
    private static void print_reprint(CharSequence text) {
        System.out.print("\r"+text+"        ");
    }
}
