import java.util.Scanner;

public class InputUtil {
    private static Scanner scanner = new Scanner(System.in);

    public static int nextInt(String message) {
        System.out.print(message);
        while (!scanner.hasNextInt()) {
            System.out.println("Please enter a valid number!");
            scanner.next();
        }
        return scanner.nextInt();
    }

    public static double nextDouble(String message) {
        System.out.print(message);
        while (!scanner.hasNextDouble()) {
            System.out.println("Please enter a valid number!");
            scanner.next();
        }
        return scanner.nextDouble();
    }

    public static String nextLine(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }
}
