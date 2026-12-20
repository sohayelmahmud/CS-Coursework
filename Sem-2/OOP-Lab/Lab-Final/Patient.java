import java.io.Serializable;

public abstract class Patient implements Serializable {
    private static final long serialVersionUID = 1L;

    private String patientId;
    private String name;
    private int age;
    private String illness;

    public Patient(String patientId, String name, int age, String illness) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        if (age <= 0) {
            throw new IllegalArgumentException("Age must be a positive number.");
        }
        if (illness == null || illness.trim().isEmpty()) {
            throw new IllegalArgumentException("Illness description cannot be empty.");
        }
        this.patientId = patientId.trim();
        this.name = name.trim();
        this.age = age;
        this.illness = illness.trim();
    }

    // Abstract methods for Part B: Polymorphism & Dynamic Dispatch
    public abstract String getCategory();

    public abstract int calculateTreatmentPriority();

    public String displayPatientDetails() {
        return String.format("ID: %s | Name: %s | Age: %d | Illness: %s | Category: %s | Priority: %d",
                patientId, name, age, illness, getCategory(), calculateTreatmentPriority());
    }

    // Getters and Setters (Encapsulation)
    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.name = name.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age <= 0) {
            throw new IllegalArgumentException("Age must be positive.");
        }
        this.age = age;
    }

    public String getIllness() {
        return illness;
    }

    public void setIllness(String illness) {
        if (illness == null || illness.trim().isEmpty()) {
            throw new IllegalArgumentException("Illness description cannot be empty.");
        }
        this.illness = illness.trim();
    }

    @Override
    public String toString() {
        return displayPatientDetails();
    }
}

class RegularPatient extends Patient {
    private static final long serialVersionUID = 1L;

    public RegularPatient(String patientId, String name, int age, String illness) {
        super(patientId, name, age, illness);
    }

    @Override
    public String getCategory() {
        return "Regular";
    }

    @Override
    public int calculateTreatmentPriority() {
        return 1; // Standard priority for regular patients
    }

    @Override
    public String displayPatientDetails() {
        return super.displayPatientDetails() + " | Status: Standard Queue";
    }
}

class EmergencyPatient extends Patient {
    private static final long serialVersionUID = 1L;

    private int emergencyLevel; // 1 (Mild) to 5 (Critical)

    public EmergencyPatient(String patientId, String name, int age, String illness, int emergencyLevel) {
        super(patientId, name, age, illness);
        setEmergencyLevel(emergencyLevel);
    }

    public int getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setEmergencyLevel(int emergencyLevel) {
        if (emergencyLevel < 1 || emergencyLevel > 5) {
            throw new IllegalArgumentException("Emergency level must be between 1 and 5.");
        }
        this.emergencyLevel = emergencyLevel;
    }

    @Override
    public String getCategory() {
        return "Emergency";
    }

    @Override
    public int calculateTreatmentPriority() {
        return 1 + emergencyLevel; // Scales from 2 to 6 (always higher than Regular)
    }

    @Override
    public String displayPatientDetails() {
        return super.displayPatientDetails() + " | Emergency Level: " + emergencyLevel + "/5";
    }
}
