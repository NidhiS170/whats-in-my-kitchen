
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {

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

        if (ingredients.isEmpty()) {
            System.out.println("You didn't enter any ingredients.");
            scanner.close();
            return;
        }

        System.out.println("\nSearching for recipes with: " + ingredients);

        HttpClient client = HttpClient.newHttpClient();

        // Use the first ingredient to search TheMealDB
        String searchIngredient = ingredients.get(0);

        String encodedIngredient = URLEncoder.encode(
                searchIngredient, StandardCharsets.UTF_8
        );

        String url = "https://www.themealdb.com/api/json/v1/1/filter.php?i="
                + encodedIngredient;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("\nAPI Response:");
        System.out.println(response.body());

        scanner.close();
    }
}



