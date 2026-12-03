/**
 * Person: ABSTRACT parent class.
 * Holds the data shared by Donor, Patient and Admin.
 * It cannot be instantiated directly (new Person() is an error).
 */
public abstract class Person {

    // ENCAPSULATION: fields are private, access only via getters/setters
    private String name;
    private String contact;

    public Person(String name, String contact) {
        setName(name);        // reuse setters so validation always runs
        setContact(contact);
    }

    public String getName() { return name; }

    public void setName(String name) {
        if (!Validator.isValidName(name)) {
            throw new IllegalArgumentException("Name must contain letters only (2-40 characters).");
        }
        this.name = name.trim();
    }

    public String getContact() { return contact; }

    public void setContact(String contact) {
        if (!Validator.isValidContact(contact)) {
            throw new IllegalArgumentException("Invalid contact number (use 10-13 digits).");
        }
        this.contact = contact.trim();
    }

    // ABSTRACTION: every child MUST provide its own version of these
    public abstract String getRole();
    public abstract String getDetails();

    @Override
    public String toString() {
        return getDetails();
    }
}
