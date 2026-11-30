
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to What's in My Kitchen!");
        System.out.print("Enter an ingredient you have: ");

        String ingredient = scanner.nextLine();

        System.out.println("You entered: " + ingredient);
        System.out.println("Ready to find some recipes!");

        scanner.close();
    }
}

