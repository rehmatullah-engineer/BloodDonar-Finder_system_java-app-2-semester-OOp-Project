    import java.util.ArrayList;

    /**
     * UI: all screen-drawing helpers (boxes, tables, messages) in one place.
     * Uses plain ASCII characters so it looks the same in every terminal.
     */
    public class UI {

        private static final int W = 64;   // total width of boxes

        private UI() { }

        private static String repeat(char c, int n) {
            return String.valueOf(c).repeat(n);
        }

        private static String border(char c) {
            return "+" + repeat(c, W - 2) + "+";
        }

        private static String center(String text) {
            int space = W - 2 - text.length();
            int left = Math.max(space / 2, 0);
            int right = Math.max(space - left, 0);
            return "|" + repeat(' ', left) + text + repeat(' ', right) + "|";
        }

        private static String boxLine(String text) {
            return String.format("|  %-" + (W - 4) + "s|", text);
        }

        private static String cut(String s, int max) {
            return s.length() <= max ? s : s.substring(0, max - 1) + ".";
        }

        /** Big title box. */
        public static void header(String title) {
            System.out.println();
            System.out.println(border('='));
            System.out.println(center(title));
            System.out.println(border('='));
        }

        /** Menu box with a title and a list of options. */
        public static void menu(String title, String... items) {
            System.out.println();
            System.out.println(border('-'));
            System.out.println(center(title));
            System.out.println(border('-'));
            for (String item : items) {
                System.out.println(boxLine(item));
            }
            System.out.println(border('-'));
        }

        public static void line(String text) { System.out.println("  " + text); }
        public static void tip(String msg)     { System.out.println("  [TIP] " + msg); }
        public static void info(String msg)    { System.out.println("  [i]   " + msg); }
        public static void success(String msg) { System.out.println("  [OK]  " + msg); }
        public static void error(String msg)   { System.out.println("  [!]   " + msg); }

        // ---------------- tables ----------------
        public static void donorTable(ArrayList<Donor> donors) {
            if (donors.isEmpty()) {
                info("No donors to show.");
                return;
            }
            String sep = "  +--------+----------------------+-----------------+------+----------------+---------------+";
            System.out.println(sep);
            System.out.println(String.format("  | %-6s | %-20s | %-15s | %-4s | %-14s | %-13s |",
                    "ID", "Name", "Contact", "Grp", "City", "Status"));
            System.out.println(sep);
            for (Donor d : donors) {
                System.out.println(String.format("  | %-6s | %-20s | %-15s | %-4s | %-14s | %-13s |",
                        d.getDonorId(), cut(d.getName(), 20), d.getContact(), d.getBloodGroup(),
                        cut(d.getCity(), 14), d.isAvailable() ? "Available" : "Not available"));
            }
            System.out.println(sep);
        }

        public static void requestTable(ArrayList<BloodRequest> requests) {
            if (requests.isEmpty()) {
                info("No requests to show.");
                return;
            }
            String sep = "  +--------+---------------------------+---------------------------+------+----------+";
            System.out.println(sep);
            System.out.println(String.format("  | %-6s | %-25s | %-25s | %-4s | %-8s |",
                    "Req ID", "Patient", "Donor", "Grp", "Status"));
            System.out.println(sep);
            for (BloodRequest r : requests) {
                System.out.println(String.format("  | %-6s | %-25s | %-25s | %-4s | %-8s |",
                        r.getRequestId(),
                        cut(r.getPatient().getName(), 18) + " (" + r.getPatient().getPatientId() + ")",
                        cut(r.getDonor().getName(), 18) + " (" + r.getDonor().getDonorId() + ")",
                        r.getDonor().getBloodGroup(), r.getStatus()));
            }
            System.out.println(sep);
        }
    }
