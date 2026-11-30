
import java.util.Scanner;
import java.util.ArrayList;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.json.JSONArray;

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

        // Parse the JSON response
        JSONObject json = new JSONObject(response.body());
        JSONArray meals = json.optJSONArray("meals");

        if (meals == null || meals.length() == 0) {
            System.out.println("\nNo recipes found!");
        } else {
            System.out.println("\nRecipes found:\n");

            for (int i = 0; i < meals.length(); i++) {
                JSONObject meal = meals.getJSONObject(i);

                String recipeName = meal.getString("strMeal");

                System.out.println((i + 1) + ". " + recipeName);
            }
        }

        scanner.close();
    }
}




