/**
 * Validator: small utility class with static helper methods.
 * Keeps all input-checking rules in ONE place.
 */
public class Validator {

    private static final String[] VALID_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    private Validator() { }   // utility class: no objects needed

    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    /** Name: letters, spaces and dots only, 2-40 characters. */
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("^[A-Za-z][A-Za-z .]{1,39}$");
    }

    /** Accepts 10 to 13 digits, optional leading '+', e.g. 03001234567 or +923001234567 */
    public static boolean isValidContact(String contact) {
        return contact != null && contact.trim().matches("^\\+?\\d{10,13}$");
    }

    public static boolean isValidBloodGroup(String group) {
        if (group == null) return false;
        String g = group.trim().toUpperCase();
        for (String valid : VALID_GROUPS) {
            if (valid.equals(g)) return true;
        }
        return false;
    }

    /** Returns the group in standard form: " ab+ " becomes "AB+" */
    public static String normalizeGroup(String group) {
        return group.trim().toUpperCase();
    }

    /** City must be letters and spaces only. */
    public static boolean isValidCity(String city) {
        return city != null && city.trim().matches("^[A-Za-z ]{2,40}$");
    }
}
