import java.util.ArrayList;

/**
 * Patient: a person who needs blood.
 * INHERITANCE: Patient extends Person.
 */
public class Patient extends Person {

    private static int counter = 0;

    private final String patientId;
    private String requiredGroup;

    public Patient(String name, String contact, String requiredGroup) {
        super(name, contact);
        setRequiredGroup(requiredGroup);
        this.patientId = String.format("P%03d", ++counter);
    }

    public String getPatientId() { return patientId; }
    public String getRequiredGroup() { return requiredGroup; }

    public void setRequiredGroup(String requiredGroup) {
        if (!Validator.isValidBloodGroup(requiredGroup)) {
            throw new IllegalArgumentException("Unrecognised blood group.");
        }
        this.requiredGroup = Validator.normalizeGroup(requiredGroup);
    }

    /**
     * Creates a blood request to a chosen donor and stores it in the list.
     * Throws an exception if the donor is not suitable.
     */
    public void createRequest(Donor donor, ArrayList<BloodRequest> requests) {
        if (!donor.isAvailable()) {
            throw new IllegalStateException("This donor is currently not available.");
        }
        if (!donor.matches(requiredGroup)) {
            throw new IllegalStateException("Donor blood group (" + donor.getBloodGroup()
                    + ") does not match the required group (" + requiredGroup + ").");
        }
        requests.add(new BloodRequest(this, donor));
    }

    @Override
    public String getRole() { return "Patient"; }

    @Override
    public String getDetails() {
        return String.format("[Patient] ID: %s | Name: %-18s | Contact: %-14s | Needs: %s",
                patientId, getName(), getContact(), requiredGroup);
    }
}
