package v2;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

/**
 * Controller for I/O to the User
 * Prints to the Console
 * Accepts Input from the Console.
 */
public class Ui {
    private static boolean reprint = false;
    public static DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss");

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
