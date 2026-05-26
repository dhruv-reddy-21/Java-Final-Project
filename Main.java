import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final String API_KEY = System.getenv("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");

    public static void main(String[] args) {
        Economy.gdp = 10000.0;
        Economy.unemployment = 5.0;

        // STARTING WORLD: 2 Enemies, 2 Friends
        Country[] world = {
            new Country("Hostilica", 9),    // Enemy
            new Country("War-Zone", 10),    // Enemy
            new Country("Buddyville", 2),   // Friend
            new Country("Allyland", 1)      // Friend
        };
        
        ForeignPolicyManager foreignManager = new ForeignPolicyManager(world);
        EconomyManagerFiscal economyManager = new EconomyManagerFiscal(2.0, Economy.gdp, Economy.unemployment, 2.0, 500.0);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Game started. You are the Prime Minister.");

        while (true) {
            System.out.println("\n[STATUS] Enemies: " + foreignManager.countEnemies()
                + " | Friends: " + foreignManager.countFriends()
                + " | GDP: " + Economy.gdp
                + " | Inflation: " + Economy.inflation
                + " | Unemployment: " + Economy.unemployment);
            System.out.print("Enter command (or 'exit' to quit): ");
            String userInput = scanner.nextLine();

            if (userInput.equalsIgnoreCase("exit")) break;

            try {
                String rawApiResponse = callOpenAI(userInput);
                executeAction(rawApiResponse, economyManager, foreignManager);
            } catch (Exception e) {
                System.out.println("Network Error: Could not connect to OpenAI. " + e.getMessage());
            }

            if (foreignManager.countEnemies() == 0) {
                System.out.println("\n" + foreignManager.endGame());
                break;
            }
        }
        scanner.close();
    }

    private static String callOpenAI(String userInput) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        String systemPrompt = "You map user intent to game methods. Choose exactly one method.\\n" +
                "Methods:\\n" +
                "1. setInflation (needs: newRate, timelag, flexibility)\\n" +
                "2. setUnemployment (needs: newRate, flexibility)\\n" +
                "3. setGDP (needs: newRate, flexibility)\\n" +
                "4. destroyEnemy (needs no parameters)\\n\\n" +
                "Output MUST be exactly this plain text format: [METHOD:methodName|VAL1:0.0|VAL2:0.0|VAL3:0.0]";

        String sanitizedInput = userInput.replace("\"", "\\\"");
        String payload = "{"
                + "\"model\":\"gpt-4o\","
                + "\"messages\":["
                + "  {\"role\":\"system\",\"content\":\"" + systemPrompt + "\"},"
                + "  {\"role\":\"user\",\"content\":\"" + sanitizedInput + "\"}"
                + "]"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    private static void executeAction(String rawResponse, EconomyManagerFiscal economy, ForeignPolicyManager foreign) {
        String method = parseField(rawResponse, "METHOD:([a-zA-Z0-9_]+)");
        double val1 = parseDoubleField(rawResponse, "VAL1:([\\d.-]+)");
        double val2 = parseDoubleField(rawResponse, "VAL2:([\\d.-]+)");
        double val3 = parseDoubleField(rawResponse, "VAL3:([\\d.-]+)");

        if (method == null) {
            System.out.println("AI could not understand your command. Try being more specific with numbers.");
            return;
        }

        switch (method) {
            case "setInflation":
                economy.setInflation(val1, val2, val3);
                System.out.println("Action Taken: Adjusted inflation parameters.");
                break;
            case "setUnemployment":
                economy.setUnemployment(val1, val2);
                System.out.println("Action Taken: Adjusted unemployment parameters.");
                break;
            case "setGDP":
                economy.setGDP(val1, val2);
                System.out.println("Action Taken: Adjusted GDP parameters.");
                break;
            case "destroyEnemy":
                foreign.destroyEnemy();
                System.out.println("Action Taken: Launched military strike on enemy.");
                break;
            default:
                System.out.println("AI requested an unknown action: " + method);
        }
    }

    private static String parseField(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1) : null;
    }

    private static double parseDoubleField(String text, String regex) {
        String result = parseField(text, regex);
        try {
            return result != null ? Double.parseDouble(result) : 0.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}