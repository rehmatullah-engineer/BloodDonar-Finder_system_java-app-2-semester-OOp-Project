import java.util.ArrayList;

/**
 * Community Blood Donor Finder System
 * Menu-driven Java console application (OOP course project).
 */
public class Main {

    // In-memory storage (data lives only while the program runs)
    private static final ArrayList<Donor> donors = new ArrayList<>();
    private static final ArrayList<Patient> patients = new ArrayList<>();
    private static final ArrayList<BloodRequest> requests = new ArrayList<>();
    private static final Admin admin = new Admin("System Admin", "03001234567", "admin123");

    private static final String GROUPS_HINT = "Allowed blood groups : A+  A-  B+  B-  AB+  AB-  O+  O-";

    public static void main(String[] args) {
        loadSampleData();
        UI.header("COMMUNITY BLOOD DONOR FINDER SYSTEM");
        UI.info("Welcome! Find blood donors by blood group and city.");
        UI.info("4 sample donors are already loaded so you can try the search.");
        UI.info("New here? Choose option 8 for a quick User Guide.");
        UI.info("Academic demo only: medical eligibility is NOT checked.");

        boolean running = true;
        while (running) {
            UI.menu("MAIN MENU",
                    "1. Register as Donor     (I want to donate blood)",
                    "2. Register as Patient   (I need blood)",
                    "3. Search Donors         (by blood group / city)",
                    "4. Create Blood Request  (patient asks a donor)",
                    "5. View My Requests      (check request status)",
                    "6. Admin Panel           (manage donors/requests)",
                    "7. View All Users        (see everyone and IDs)",
                    "8. Help / User Guide     (how to use this program)",
                    "0. Exit");
            int choice = InputHelper.readInt("  Type a number (0-8) and press Enter : ", 0, 8);
            switch (choice) {
                case 1 -> { registerDonor();   InputHelper.pause(); }
                case 2 -> { registerPatient(); InputHelper.pause(); }
                case 3 -> { searchDonors();    InputHelper.pause(); }
                case 4 -> { createRequest();   InputHelper.pause(); }
                case 5 -> { viewMyRequests();  InputHelper.pause(); }
                case 6 -> adminPanel();
                case 7 -> { showAllUsers();    InputHelper.pause(); }
                case 8 -> { showHelp();        InputHelper.pause(); }
                case 0 -> running = false;
            }
        }
        UI.header("THANK YOU - STAY HEALTHY, SAVE LIVES");
    }

    // ---------- 1. Register donor ----------
    private static void registerDonor() {
        UI.header("DONOR REGISTRATION");
        UI.tip("Fill in each line and press Enter. Examples are in brackets.");
        UI.tip(GROUPS_HINT);
        System.out.println();
        String name = InputHelper.readName("  Full name        (e.g. Ali Raza)      : ");
        String contact = InputHelper.readContact("  Contact number   (e.g. 03001234567)   : ");
        String group = InputHelper.readBloodGroup("  Blood group      (e.g. O+)            : ");
        String city = InputHelper.readCity("  City             (e.g. Bahawalpur)    : ");

        Donor donor = new Donor(name, contact, group, city);
        System.out.println();
        if (donor.register(donors)) {
            UI.success("Thank you, " + donor.getName() + "! You are registered as a donor.");
            UI.success("Your Donor ID is " + donor.getDonorId() + "  (keep it for reference)");
        } else {
            UI.error("This contact number is already registered. Nothing was added.");
        }
    }

    // ---------- 2. Register patient ----------
    private static void registerPatient() {
        UI.header("PATIENT REGISTRATION");
        UI.tip("Fill in each line and press Enter. Examples are in brackets.");
        UI.tip(GROUPS_HINT);
        System.out.println();
        String name = InputHelper.readName("  Patient name     (e.g. Bilal Hussain) : ");
        String contact = InputHelper.readContact("  Contact number   (e.g. 03001112233)   : ");
        String group = InputHelper.readBloodGroup("  Blood group NEEDED (e.g. O+)          : ");

        Patient p = new Patient(name, contact, group);
        patients.add(p);
        System.out.println();
        UI.success("Registered successfully!");
        UI.success("Your Patient ID is " + p.getPatientId() + "  - you need it for options 4 and 5.");
        UI.tip("Next step: choose 3 to find donors, then 4 to send a request.");
    }

    // ---------- 3. Search ----------
    private static void searchDonors() {
        UI.header("SEARCH DONORS");
        UI.tip(GROUPS_HINT);
        UI.tip("Leave City empty and press Enter to search ALL cities.");
        System.out.println();
        String group = InputHelper.readBloodGroup("  Blood group needed (e.g. O+)                 : ");
        String city = InputHelper.readOptional("  City (e.g. Bahawalpur, or press Enter = any) : ");

        ArrayList<Donor> found = new ArrayList<>();
        for (Donor d : donors) {
            // Overloaded method: with city, or without city
            boolean match = city.isEmpty() ? d.matches(group) : d.matches(group, city);
            if (match) found.add(d);
        }
        System.out.println();
        if (found.isEmpty()) {
            UI.info("No donor found for " + group + (city.isEmpty() ? "." : " in " + city + "."));
            UI.tip("Try again with City empty to search every city.");
        } else {
            UI.donorTable(found);
            UI.success(found.size() + " donor(s) found.");
            UI.tip("To ask a donor for blood, register as a patient (2), then choose 4.");
        }
    }

    // ---------- 4. Create request ----------
    private static void createRequest() {
        UI.header("CREATE BLOOD REQUEST");
        UI.tip("Your Patient ID was shown when you registered (e.g. P001).");
        UI.tip("Forgot it? Go back and choose 7 to see all IDs.");
        System.out.println();
        Patient p = findPatient(InputHelper.readText("  Your Patient ID (e.g. P001) : "));
        if (p == null) {
            UI.error("Patient not found. Register first using option 2.");
            return;
        }
        ArrayList<Donor> available = new ArrayList<>();
        for (Donor d : donors) {
            if (d.matches(p.getRequiredGroup()) && d.isAvailable()) available.add(d);
        }
        System.out.println();
        UI.info("Hello " + p.getName() + ". Available donors for blood group " + p.getRequiredGroup() + ":");
        if (available.isEmpty()) {
            UI.info("No available donors for this blood group right now.");
            return;
        }
        UI.donorTable(available);
        UI.tip("Type the ID from the first column of the table. Example: D001");
        Donor chosen = Admin.findDonor(available, InputHelper.readText("  Donor ID to request : "));
        if (chosen == null) {
            UI.error("That ID is not in the table above. Please try again.");
            return;
        }
        try {
            p.createRequest(chosen, requests);
            BloodRequest r = requests.get(requests.size() - 1);
            System.out.println();
            UI.success("Request sent! Your Request ID is " + r.getRequestId() + ".");
            UI.info("Status: PENDING (waiting for the admin to accept or reject).");
            UI.tip("Choose 5 later to check the status.");
        } catch (IllegalStateException e) {
            UI.error(e.getMessage());
        }
    }

    // ---------- 5. View my requests ----------
    private static void viewMyRequests() {
        UI.header("MY REQUESTS");
        UI.tip("Enter the Patient ID you got at registration. Example: P001");
        System.out.println();
        Patient p = findPatient(InputHelper.readText("  Your Patient ID : "));
        if (p == null) {
            UI.error("Patient not found. Check the ID (option 7 shows all IDs).");
            return;
        }
        ArrayList<BloodRequest> mine = new ArrayList<>();
        for (BloodRequest r : requests) {
            if (r.getPatient() == p) mine.add(r);
        }
        System.out.println();
        if (mine.isEmpty()) {
            UI.info("You have no requests yet. Choose 4 to create one.");
        } else {
            UI.requestTable(mine);
            UI.tip("PENDING = waiting, ACCEPTED = donor confirmed, REJECTED = declined.");
        }
    }

    // ---------- 6. Admin ----------
    private static void adminPanel() {
        UI.header("ADMIN LOGIN");
        UI.tip("Demo password: admin123   (you get 3 tries)");
        System.out.println();
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (admin.login(InputHelper.readText("  Password : "))) {
                adminMenu();
                return;
            }
            UI.error("Wrong password (" + attempt + " of 3).");
        }
        UI.error("Too many wrong attempts. Returning to the main menu.");
        InputHelper.pause();
    }

    private static void adminMenu() {
        UI.success("Login successful. Welcome, " + admin.getName() + ".");
        while (true) {
            UI.menu("ADMIN PANEL",
                    "1. Manage Donors    (view / remove / on-off)",
                    "2. Manage Requests  (accept / reject)",
                    "0. Logout");
            int c = InputHelper.readInt("  Type a number (0-2) and press Enter : ", 0, 2);
            if (c == 0) return;
            if (c == 1) admin.manageDonors(donors);
            else admin.manageRequests(requests);
        }
    }

    // ---------- 7. Polymorphism demo ----------
    private static void showAllUsers() {
        UI.header("ALL REGISTERED USERS");
        ArrayList<Person> everyone = new ArrayList<>();
        everyone.add(admin);
        everyone.addAll(donors);
        everyone.addAll(patients);
        // RUNTIME POLYMORPHISM: same call, each object runs its own getDetails()
        for (Person person : everyone) {
            UI.line(person.getDetails());
        }
        System.out.println();
        UI.info("Total users: " + everyone.size());
        UI.tip("D... = Donor ID, P... = Patient ID, A... = Admin ID.");
    }

    // ---------- 8. Help ----------
    private static void showHelp() {
        UI.header("USER GUIDE");
        UI.line("WHAT IS THIS PROGRAM?");
        UI.line("  It helps patients find blood donors by blood group and city.");
        UI.line("");
        UI.line("IF YOU WANT TO DONATE BLOOD");
        UI.line("  1) Choose 1 and enter your name, number, blood group, city.");
        UI.line("  2) Note your Donor ID (example: D005).");
        UI.line("");
        UI.line("IF YOU NEED BLOOD");
        UI.line("  1) Choose 2 and register. Note your Patient ID (example: P001).");
        UI.line("  2) Choose 3 to search donors by blood group (and city).");
        UI.line("  3) Choose 4, type your Patient ID, then pick a Donor ID.");
        UI.line("  4) Choose 5 to see if your request is ACCEPTED or REJECTED.");
        UI.line("");
        UI.line("IF YOU ARE THE ADMIN");
        UI.line("  Choose 6, password admin123. Then manage donors or accept/reject");
        UI.line("  requests. Accepted donors become 'Not available'.");
        UI.line("");
        UI.line("INPUT RULES");
        UI.line("  Name     : letters only          e.g. Ali Raza");
        UI.line("  Contact  : 10-13 digits          e.g. 03001234567");
        UI.line("  Group    : A+ A- B+ B- AB+ AB- O+ O-   (capital or small letters)");
        UI.line("  City     : letters only          e.g. Bahawalpur");
        UI.line("  Menus    : type the number, then press Enter");
        UI.line("");
        UI.line("GOOD TO KNOW");
        UI.line("  * Wrong input never crashes the program; it simply asks again.");
        UI.line("  * Data is kept in memory only: closing the program clears it.");
    }

    private static Patient findPatient(String id) {
        for (Patient p : patients) if (p.getPatientId().equalsIgnoreCase(id.trim())) return p;
        return null;
    }

    private static void loadSampleData() {
        new Donor("Ali Raza", "03111234567", "O+", "Bahawalpur").register(donors);
        new Donor("Sara Khan", "03221234567", "A+", "Bahawalpur").register(donors);
        new Donor("Usman Ahmed", "03331234567", "O+", "Multan").register(donors);
        new Donor("Hina Malik", "03451234567", "B-", "Lahore").register(donors);
    }
}
