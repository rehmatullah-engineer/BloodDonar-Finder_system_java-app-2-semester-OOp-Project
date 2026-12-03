import java.util.Scanner;

/**
 * InputHelper: ONE shared Scanner plus methods that keep asking until the input is valid.
 * Every error message explains WHAT is wrong and gives an EXAMPLE.
 */
public class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    private InputHelper() { }

    private static String next(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {          // input finished (e.g. Ctrl+D)
            System.out.println("\n  Input closed. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public static String readText(String prompt) {
        String s = next(prompt);
        while (!Validator.isNotEmpty(s)) {
            UI.error("This cannot be empty. Please type something and press Enter.");
            s = next(prompt);
        }
        return s;
    }

    /** May be left empty (returns ""). */
    public static String readOptional(String prompt) {
        return next(prompt);
    }

    public static String readName(String prompt) {
        String s = next(prompt);
        while (!Validator.isValidName(s)) {
            UI.error("Name must have letters only (2-40 characters). Example: Ali Raza");
            s = next(prompt);
        }
        return s;
    }

    public static String readContact(String prompt) {
        String s = next(prompt);
        while (!Validator.isValidContact(s)) {
            UI.error("Number must be 10-13 digits, no spaces or dashes. Example: 03001234567");
            s = next(prompt);
        }
        return s;
    }

    public static String readBloodGroup(String prompt) {
        String s = next(prompt);
        while (!Validator.isValidBloodGroup(s)) {
            UI.error("'" + s + "' is not a valid blood group.");
            UI.error("Type exactly one of: A+  A-  B+  B-  AB+  AB-  O+  O-");
            s = next(prompt);
        }
        return Validator.normalizeGroup(s);
    }

    public static String readCity(String prompt) {
        String s = next(prompt);
        while (!Validator.isValidCity(s)) {
            UI.error("City must have letters only (2-40 characters). Example: Bahawalpur");
            s = next(prompt);
        }
        return s;
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = next(prompt);
            try {
                int value = Integer.parseInt(s);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            UI.error("Please type a number between " + min + " and " + max + ", then press Enter.");
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String s = next(prompt).toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            UI.error("Please type Y for yes or N for no.");
        }
    }

    /** Stops the screen so the user can read the result before the menu returns. */
    public static void pause() {
        next("\n  Press Enter to go back to the menu...");
    }
}
