/**
 * BloodRequest: links one Patient with one Donor and tracks the outcome.
 * COMPOSITION/ASSOCIATION: a request "has a" patient and "has a" donor.
 */
public class BloodRequest {

    /** Allowed statuses. An enum prevents typing mistakes like "Acepted". */
    public enum Status { PENDING, ACCEPTED, REJECTED }

    private static int counter = 0;

    private final String requestId;
    private final Patient patient;
    private final Donor donor;
    private Status status;

    public BloodRequest(Patient patient, Donor donor) {
        this.patient = patient;
        this.donor = donor;
        this.status = Status.PENDING;
        this.requestId = String.format("R%03d", ++counter);
    }

    public String getRequestId() { return requestId; }
    public Patient getPatient() { return patient; }
    public Donor getDonor() { return donor; }
    public Status getStatus() { return status; }

    /** Only a PENDING request can be changed. Accepting marks the donor unavailable. */
    public void updateStatus(Status newStatus) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Request " + requestId + " is already " + status + ".");
        }
        if (newStatus == Status.PENDING) {
            throw new IllegalArgumentException("Choose ACCEPTED or REJECTED.");
        }
        this.status = newStatus;
        if (newStatus == Status.ACCEPTED) {
            donor.setAvailable(false);
        }
    }

    @Override
    public String toString() {
        return String.format("[Request] ID: %s | Patient: %s (%s) | Donor: %s (%s, %s) | Status: %s",
                requestId, patient.getName(), patient.getPatientId(),
                donor.getName(), donor.getDonorId(), donor.getBloodGroup(), status);
    }
}
