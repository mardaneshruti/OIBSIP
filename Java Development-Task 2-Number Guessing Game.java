import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class NumberGuessingGame {

      static Scanner sc = new Scanner(System.in);
     public static void main(String[] args) {
        Random rand = new Random();
        List<String>history=new ArrayList<>();
        int round = 0;
        int wins = 0;
    // Checks whether the player wants to continue playing 
        boolean playAgain = true;

        System.out.println("=== NUMBER GUESSING GAME ===");

        while (playAgain) {
            round++;

    // Asking the player to choose difficulty level
            System.out.println("\n--- Round " + round + " ---");
            System.out.println("Choose difficulty:");
            System.out.println("  1. Easy   (1-50,  10 attempts)");
            System.out.println("  2. Medium (1-100,  7 attempts)");
            System.out.println("  3. Hard   (1-200,  5 attempts)");
            int level = readInt("Enter 1, 2 or 3: ", 1, 3);

            int max;
            int maxAttempts;
            if (level == 1) {
                max = 50;
                maxAttempts = 10;
            } else if (level == 2) {
                max = 100;
                maxAttempts = 7;
            } else {
                max = 200;
                maxAttempts = 5;
            }

    // Computer picks a random number for player to guess
            int secret = rand.nextInt(max) + 1;
            int attempts = 0;
            boolean won = false;

            System.out.println("\nI am thinking of a number between 1 and " + max + ".");
            System.out.println("You have " + maxAttempts + " attempts.");

    // Player keeps guessing until the number is correct or the attempts are over 
            while (attempts < maxAttempts) {
                System.out.println("\nAttempt " + (attempts + 1) + " of " + maxAttempts
                        + " (" + (maxAttempts - attempts) + " left)");
                int guess = readInt("Enter your guess (1-" + max + "): ", 1, max);
                attempts++;

                if (guess == secret) {
                    System.out.println("Correct!");
                    won = true;
                    break;
                } else if (guess > secret) {
                    System.out.println("Too High!");
                } else {
                    System.out.println("Too Low!");
                }
            }

    // Displaying the result of the current round
            String summary;
            if (won) {
                wins++;
                summary = "Round " + round + " - guessed in " + attempts + " attempts";
            } else {
                System.out.println("\nYou Lost! The number was " + secret + ".");
                summary = "Round " + round + " - not guessed (number was " + secret + ")";
            }
            history.add(summary);

            System.out.println("\n>> " + summary);

    // Tracking the score
            System.out.println("\n===== SCOREBOARD =====");
            for (String s : history) {
                System.out.println(s);
            }
            System.out.println("Won " + wins + " of " + round + " rounds");
            System.out.println("======================");

    // Asking the player if they want to play another round
            playAgain = askYesNo("\nPlay again? (yes/no): ");
        }

        System.out.println("\nThanks for playing. Bye!");
        sc.close();
    }

    // Keeps asking until the user enters a whole number between min and max
    static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number. Try again.");
            }
        }
    }

    // Keeps asking until the user types yes/y or no/n
    static boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String ans = sc.nextLine().trim().toLowerCase();
            if (ans.equals("yes") || ans.equals("y")) {
                return true;
            }
            if (ans.equals("no") || ans.equals("n")) {
                return false;
            }
            System.out.println("Please type yes or no.");
        }
    }
} 