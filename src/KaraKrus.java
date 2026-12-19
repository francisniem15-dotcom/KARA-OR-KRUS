import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

public class KaraKrus {
    private static final int STARTING_POINTS = 100;

    private enum Choice {
        HEADS, BALANCED, TAILS
    }

    public static void main(String[] args) {
        Random random = new Random();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                System.out.println("\n=== KARA KRUS: A Two-Coin Betting Game ===");
                System.out.println("1. Play");
                System.out.println("2. How to Play");
                System.out.println("3. Exit");

                int menuChoice = readInt(scanner, "Choose an option: ", 1, 3);

                switch (menuChoice) {
                    case 1:
                        playGame(scanner, random);
                        break;
                    case 2:
                        showInstructions();
                        break;
                    default:
                        running = false;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended.");
        }

        System.out.println("\nThanks for playing Kara Krus. Goodbye!");
    }

    private static void showInstructions() {
        System.out.println("\n--- HOW TO PLAY ---");
        System.out.println("Two coins are tossed each round. You start with "
                + STARTING_POINTS + " points.");
        System.out.println("Pick an outcome and bet some of your points:");
        System.out.println("  Heads    - Both coins Heads: win your bet (1:1).");
        System.out.println("             One of each: your bet is returned.");
        System.out.println("             Both Tails: you lose your bet.");
        System.out.println("  Tails    - Both coins Tails: win your bet (1:1).");
        System.out.println("             One of each: your bet is returned.");
        System.out.println("             Both Heads: you lose your bet.");
        System.out.println("  Balanced - One Head and one Tail: win your bet (1:1).");
        System.out.println("             Otherwise you lose your bet.");
        System.out.println("The game ends when you run out of points or quit.");
    }

    private static void playGame(Scanner scanner, Random random) {
        int points = STARTING_POINTS;

        System.out.println("\nYou start with " + points + " points.");

        while (points > 0) {
            System.out.println("\nYour points: " + points);
            System.out.println("1. Heads (both coins Heads)");
            System.out.println("2. Balanced (one Head and one Tail)");
            System.out.println("3. Tails (both coins Tails)");
            System.out.println("4. Quit to main menu");

            int menuChoice = readInt(scanner, "Choose an option: ", 1, 4);

            if (menuChoice == 4) {
                break;
            }

            Choice choice = Choice.values()[menuChoice - 1];

            int bet = readBet(scanner, points);

            // The bet is deducted first; the return (if any) is added back.
            points -= bet;

            boolean heads1 = tossCoin(random);
            boolean heads2 = tossCoin(random);

            System.out.println("Coin 1: " + (heads1 ? "Heads" : "Tails"));
            System.out.println("Coin 2: " + (heads2 ? "Heads" : "Tails"));

            int returnMultiplier = getReturnMultiplier(choice, heads1, heads2);
            points += bet * returnMultiplier;

            if (returnMultiplier > 1) {
                int profit = bet * (returnMultiplier - 1);
                System.out.println("You won " + profit + " points!");
            } else if (returnMultiplier == 1) {
                System.out.println("Push: your bet of " + bet + " points was returned.");
            } else {
                System.out.println("No match. You lost " + bet + " points.");
            }
        }

        if (points == 0) {
            System.out.println("\nYou ran out of points!");
        }
        System.out.println("Game over! You finished with " + points + " points.");
    }

    /** Returns true for Heads, false for Tails. */
    private static boolean tossCoin(Random random) {
        return random.nextBoolean();
    }

    /**
     * Total points returned per point bet (stake included).
     * 0 = loss, 1 = push (stake back), 2 = win 1:1.
     */
    private static int getReturnMultiplier(Choice choice, boolean heads1, boolean heads2) {
        boolean bothHeads = heads1 && heads2;
        boolean bothTails = !heads1 && !heads2;
        boolean split = heads1 != heads2;

        switch (choice) {
            case HEADS:
                return bothHeads ? 2 : split ? 1 : 0;
            case TAILS:
                return bothTails ? 2 : split ? 1 : 0;
            case BALANCED:
                return split ? 2 : 0; // fair 1:1 payout (50% chance)
            default:
                return 0;
        }
    }

    private static int readBet(Scanner scanner, int points) {
        while (true) {
            System.out.print("How many points do you want to bet? ");

            if (scanner.hasNextInt()) {
                int bet = scanner.nextInt();

                if (bet > points) {
                    System.out.println("Your points are insufficient. You only have "
                            + points + " points.");
                } else if (bet < 1) {
                    System.out.println("Your bet must be at least 1 point.");
                } else {
                    return bet;
                }
            } else {
                scanner.next(); // Discard invalid input (throws at end of input).
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                scanner.next(); // Discard invalid input (throws at end of input).
            }

            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
}