
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ArrayList<String> ingredients = new ArrayList<>();

        System.out.println("Welcome to What's in My Kitchen!");
        System.out.println("Enter the ingredients you have.");
        System.out.println("Type 'done' when you are finished.");

        while (true) {
            System.out.print("Ingredient: ");
            String ingredient = scanner.nextLine().trim();

            if (ingredient.equalsIgnoreCase("done")) {
                break;
            }

            if (!ingredient.isEmpty()) {
                ingredients.add(ingredient);
            }
        }

        System.out.println("\nYour ingredients:");

        for (String ingredient : ingredients) {
            System.out.println("- " + ingredient);
        }

        System.out.println("\nReady to find some recipes!");

        scanner.close();
    }
}

