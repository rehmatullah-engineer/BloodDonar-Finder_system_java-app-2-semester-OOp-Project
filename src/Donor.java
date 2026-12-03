import java.util.ArrayList;

/**
 * Donor: a volunteer who can give blood.
 * INHERITANCE: Donor extends Person.
 */
public class Donor extends Person {

    private static int counter = 0;      // shared by all donors, used to make IDs

    private final String donorId;
    private String bloodGroup;
    private String city;
    private boolean available;

    public Donor(String name, String contact, String bloodGroup, String city) {
        super(name, contact);            // call parent constructor
        setBloodGroup(bloodGroup);
        setCity(city);
        this.available = true;
        this.donorId = String.format("D%03d", ++counter);   // D001, D002, ...
    }

    // ---------- getters / setters (with validation) ----------
    public String getDonorId() { return donorId; }
    public String getBloodGroup() { return bloodGroup; }
    public String getCity() { return city; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public void setBloodGroup(String bloodGroup) {
        if (!Validator.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Unrecognised blood group.");
        }
        this.bloodGroup = Validator.normalizeGroup(bloodGroup);
    }

    public void setCity(String city) {
        if (!Validator.isValidCity(city)) {
            throw new IllegalArgumentException("Invalid city name.");
        }
        this.city = city.trim();
    }

    /** Adds this donor to the list. Returns false if the contact number is already registered. */
    public boolean register(ArrayList<Donor> donors) {
        for (Donor d : donors) {
            if (d.getContact().equals(this.getContact())) {
                return false;
            }
        }
        donors.add(this);
        return true;
    }

    // METHOD OVERLOADING: same name, different parameters (compile-time polymorphism)
    public boolean matches(String group, String city) {
        return matches(group) && this.city.equalsIgnoreCase(city.trim());
    }

    public boolean matches(String group) {
        return this.bloodGroup.equalsIgnoreCase(group.trim());
    }

    // METHOD OVERRIDING: replaces the abstract methods of Person
    @Override
    public String getRole() { return "Donor"; }

    @Override
    public String getDetails() {
        return String.format("[Donor]   ID: %s | Name: %-18s | Contact: %-14s | Group: %-3s | City: %-12s | %s",
                donorId, getName(), getContact(), bloodGroup, city,
                available ? "Available" : "Not available");
    }
}
