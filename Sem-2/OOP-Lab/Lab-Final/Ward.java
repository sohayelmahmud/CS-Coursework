import java.util.ArrayList;
import java.util.List;

public class Ward {
    public static final int MAX_CAPACITY = 10;

    private int wardNumber;
    private Doctor supervisingDoctor;
    private List<Patient> admittedPatients;

    public Ward(int wardNumber, Doctor supervisingDoctor) {
        if (supervisingDoctor == null) {
            throw new IllegalArgumentException("A ward must have a supervising doctor.");
        }
        this.wardNumber = wardNumber;
        this.supervisingDoctor = supervisingDoctor;
        this.admittedPatients = new ArrayList<>();
    }

    public void admitPatient(Patient patient) {
        if (admittedPatients.size() >= MAX_CAPACITY) {
            throw new IllegalStateException("Ward " + wardNumber + " is full.");
        }
        if (findPatientById(patient.getPatientId()) != null) {
            throw new IllegalStateException("Patient already admitted in this ward.");
        }
        admittedPatients.add(patient);
    }

    public boolean dischargePatient(String patientId) {
        return admittedPatients.removeIf(p -> p.getPatientId().equalsIgnoreCase(patientId));
    }
    // public boolean dischargePatient(String patientId) {
    // for (int i = 0; i < admittedPatients.size(); i++) {
    // Patient p = admittedPatients.get(i);
    // if (p.getPatientId().equalsIgnoreCase(patientId)) {
    // admittedPatients.remove(i);
    // return true;
    // }
    // }
    // return false;
    // }

    public Patient findPatientById(String patientId) {
        for (Patient p : admittedPatients) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                return p;
            }
        }
        return null;
    }

    public int getWardNumber() {
        return wardNumber;
    }

    public Doctor getSupervisingDoctor() {
        return supervisingDoctor;
    }

    public void setSupervisingDoctor(Doctor supervisingDoctor) {
        if (supervisingDoctor == null) {
            throw new IllegalArgumentException("Supervising doctor cannot be null.");
        }
        this.supervisingDoctor = supervisingDoctor;
    }

    public List<Patient> getAdmittedPatients() {
        return admittedPatients;
    }

    public int getCurrentOccupancy() {
        return admittedPatients.size();
    }

    @Override
    public String toString() {
        return "Ward " + wardNumber + " | Doctor: " + supervisingDoctor.getName() +
                " | Occupancy: " + admittedPatients.size() + "/" + MAX_CAPACITY;
    }
}
