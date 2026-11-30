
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        ArrayList<String> ingredients = new ArrayList<>();

        System.out.println("\nWelcome to What's in My Kitchen!");
        System.out.println("1. Search for recipes");
        System.out.println("2. View favorite recipes");
        System.out.print("Choose an option: ");

        String menuChoice = scanner.nextLine();

        if (menuChoice.equals("2")) {
            try {
                displayFavorites();
            } catch (IOException e) {
                System.out.println("Unable to load favorite recipes.");
            }

            scanner.close();
            return;
        } else if (!menuChoice.equals("1")) {
            System.out.println("Invalid menu option.");
            scanner.close();
            return;
        }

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

        HttpResponse<String> response;

        try {
            response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (Exception e) {
            System.out.println("Unable to connect to the recipe service. Please try again later.");
            scanner.close();
            return;
        }

        // Parse the JSON response
        if (response.statusCode() != 200) {
            System.out.println("Recipe search failed. Please try again later.");
            scanner.close();
            return;
        }

        JSONObject json = new JSONObject(response.body());
        JSONArray meals = json.optJSONArray("meals");

        if (meals == null || meals.length() == 0) {
            System.out.println("\nNo recipes found!");
            scanner.close();
            return;
        }

        // Display matching recipes
        System.out.println("\nRecipes found:\n");

        ArrayList<String> recipeIds = new ArrayList<>();

        for (int i = 0; i < meals.length(); i++) {
            JSONObject meal = meals.getJSONObject(i);

            String recipeName = meal.getString("strMeal");
            String recipeId = meal.getString("idMeal");

            recipeIds.add(recipeId);

            System.out.println((i + 1) + ". " + recipeName);
        }

        System.out.print("\nEnter the number of the recipe you'd like to view: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.close();
            return;
        }

        int choice = scanner.nextInt();

        if (choice < 1 || choice > recipeIds.size()) {
            System.out.println("Invalid recipe selection. Please choose a number from the list.");
            scanner.close();
            return;
        }

        // Retrieve the selected recipe's ID
        String selectedId = recipeIds.get(choice - 1);

        // Request full recipe details
        String detailsUrl = "https://www.themealdb.com/api/json/v1/1/lookup.php?i="
                + selectedId;

        HttpRequest detailsRequest = HttpRequest.newBuilder()
                .uri(URI.create(detailsUrl))
                .GET()
                .build();

        HttpResponse<String> detailsResponse;

        try {
            detailsResponse = client.send(
                    detailsRequest,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (Exception e) {
            System.out.println("Unable to retrieve recipe details. Please try again later.");
            scanner.close();
            return;
        }

        if (detailsResponse.statusCode() != 200) {
            System.out.println("Unable to retrieve recipe details. Please try again later.");
            scanner.close();
            return;
        }

        JSONObject detailsJson = new JSONObject(detailsResponse.body());
        JSONArray detailsMeals = detailsJson.optJSONArray("meals");

        if (detailsMeals == null || detailsMeals.length() == 0) {
            System.out.println("Recipe details could not be found.");
            scanner.close();
            return;
        }

        JSONObject recipe = detailsMeals.getJSONObject(0);


        // Display recipe details
        System.out.println("\n==================================");
        System.out.println(recipe.getString("strMeal"));
        System.out.println("==================================");

        System.out.println("\nIngredients:");

        for (int i = 1; i <= 20; i++) {
            String ingredient = recipe.optString("strIngredient" + i).trim();
            String measurement = recipe.optString("strMeasure" + i).trim();

            if (!ingredient.isEmpty()) {
                System.out.println("- " + measurement + " " + ingredient);
            }
        }

        System.out.println("\nInstructions:");
        System.out.println(recipe.getString("strInstructions"));

// Ask whether the user wants to save the recipe
        scanner.nextLine();

        System.out.print("\nWould you like to save this recipe to your favorites? (yes/no): ");
        String saveChoice = scanner.nextLine();

        if (saveChoice.equalsIgnoreCase("yes")) {
            try {
                saveFavorite(
                        recipe.getString("idMeal"),
                        recipe.getString("strMeal")
                );
            } catch (IOException e) {
                System.out.println("Unable to save this recipe.");
            }
        }

        scanner.close();
    }

    // Load saved favorite recipes
    public static JSONArray loadFavorites() throws IOException {
        Path file = Path.of("favorites.json");

        if (!Files.exists(file)) {
            JSONObject data = new JSONObject();
            data.put("favorites", new JSONArray());

            Files.writeString(file, data.toString(4));
        }

        JSONObject data = new JSONObject(Files.readString(file));

        return data.optJSONArray("favorites");
    }

    // Save a recipe to favorites
    public static void saveFavorite(String recipeId, String recipeName)
            throws IOException {

        JSONArray favorites = loadFavorites();

        // Check for duplicate recipes
        for (int i = 0; i < favorites.length(); i++) {
            JSONObject favorite = favorites.getJSONObject(i);

            if (favorite.getString("id").equals(recipeId)) {
                System.out.println("This recipe is already in your favorites!");
                return;
            }
        }

        JSONObject newFavorite = new JSONObject();
        newFavorite.put("id", recipeId);
        newFavorite.put("name", recipeName);

        favorites.put(newFavorite);

        JSONObject data = new JSONObject();
        data.put("favorites", favorites);

        Files.writeString(Path.of("favorites.json"), data.toString(4));

        System.out.println("Recipe saved to favorites!");
    }

    // Display saved favorite recipes
    public static void displayFavorites() throws IOException {
        JSONArray favorites = loadFavorites();

        if (favorites.length() == 0) {
            System.out.println("You haven't saved any favorite recipes yet.");
            return;
        }

        System.out.println("\nYour Favorite Recipes:");

        for (int i = 0; i < favorites.length(); i++) {
            JSONObject favorite = favorites.getJSONObject(i);

            System.out.println(
                    (i + 1) + ". " + favorite.getString("name")
            );
        }
    }
}
