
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

        scanner.close();
    }
}
