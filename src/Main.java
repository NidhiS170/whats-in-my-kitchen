
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

        System.out.println("\nYour ingredients: " + ingredients);

        HttpClient client = HttpClient.newHttpClient();

        String url = "https://www.themealdb.com/api/json/v1/1/filter.php?i=chicken";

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


