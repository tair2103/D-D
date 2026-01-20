package ui;
import java.util.Scanner;

public class CLI extends View {
    private final Scanner scanner = new Scanner(System.in);

    public void display(String message) { System.out.println(message); }

    public String getUserInput() { return scanner.nextLine(); }
}
