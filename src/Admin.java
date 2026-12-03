import java.util.ArrayList;

/**
 * Admin: manages donors and blood requests.
 * INHERITANCE: Admin extends Person.
 */
public class Admin extends Person {

    private static int counter = 0;

    private final String adminId;
    private final String password;

    public Admin(String name, String contact, String password) {
        super(name, contact);
        this.password = password;
        this.adminId = String.format("A%03d", ++counter);
    }

    public String getAdminId() { return adminId; }

    public boolean login(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    /** Sub-menu to view, remove or change availability of donors. */
    public void manageDonors(ArrayList<Donor> donors) {
        while (true) {
            UI.menu("MANAGE DONORS",
                    "1. View all donors",
                    "2. Remove a donor",
                    "3. Switch donor Available / Not available",
                    "0. Back to Admin Panel");
            int c = InputHelper.readInt("  Type a number (0-3) and press Enter : ", 0, 3);
            if (c == 0) return;

            System.out.println();
            UI.donorTable(donors);
            if (c == 1 || donors.isEmpty()) continue;

            UI.tip("Look at the ID column above. Example: D001");
            Donor d = findDonor(donors, InputHelper.readText("  Donor ID : "));
            if (d == null) {
                UI.error("No donor with that ID. Check the table above and try again.");
            } else if (c == 2) {
                if (InputHelper.readYesNo("  Remove " + d.getName() + " (" + d.getDonorId() + ")? (Y/N) : ")) {
                    donors.remove(d);
                    UI.success("Donor " + d.getDonorId() + " removed.");
                } else {
                    UI.info("Cancelled. Nothing was removed.");
                }
            } else {
                d.setAvailable(!d.isAvailable());
                UI.success(d.getDonorId() + " is now " + (d.isAvailable() ? "Available." : "Not available."));
            }
        }
    }

    /** Sub-menu to view requests and accept/reject pending ones. */
    public void manageRequests(ArrayList<BloodRequest> requests) {
        while (true) {
            UI.menu("MANAGE REQUESTS",
                    "1. View all requests",
                    "2. Accept or reject a pending request",
                    "0. Back to Admin Panel");
            int c = InputHelper.readInt("  Type a number (0-2) and press Enter : ", 0, 2);
            if (c == 0) return;

            System.out.println();
            UI.requestTable(requests);
            if (c == 1 || requests.isEmpty()) continue;

            UI.tip("Only requests with status PENDING can be changed. Example ID: R001");
            BloodRequest r = findRequest(requests, InputHelper.readText("  Request ID : "));
            if (r == null) {
                UI.error("No request with that ID. Check the table above and try again.");
                continue;
            }
            int s = InputHelper.readInt("  Type 1 to ACCEPT or 2 to REJECT : ", 1, 2);
            try {
                r.updateStatus(s == 1 ? BloodRequest.Status.ACCEPTED : BloodRequest.Status.REJECTED);
                UI.success("Request " + r.getRequestId() + " is now " + r.getStatus() + ".");
                if (r.getStatus() == BloodRequest.Status.ACCEPTED) {
                    UI.info("Donor " + r.getDonor().getName() + " is now marked Not available.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                UI.error(e.getMessage());
            }
        }
    }

    // ---------- helpers ----------
    public static Donor findDonor(ArrayList<Donor> donors, String id) {
        for (Donor d : donors) if (d.getDonorId().equalsIgnoreCase(id.trim())) return d;
        return null;
    }

    public static BloodRequest findRequest(ArrayList<BloodRequest> requests, String id) {
        for (BloodRequest r : requests) if (r.getRequestId().equalsIgnoreCase(id.trim())) return r;
        return null;
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public String getDetails() {
        return String.format("[Admin]   ID: %s | Name: %-18s | Contact: %s",
                adminId, getName(), getContact());
    }
}
