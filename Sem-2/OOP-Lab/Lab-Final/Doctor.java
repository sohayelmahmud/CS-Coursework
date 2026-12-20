public class Doctor implements Identifiable {
    private String doctorId;
    private String name;
    private String specialization;

    public Doctor(String doctorId, String name, String specialization) {
        if (doctorId == null || doctorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty.");
        }
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        this.doctorId = doctorId.trim();
        this.name = name.trim();
        this.specialization = specialization.trim();
    }

    @Override
    public String getId() {
        return doctorId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        this.specialization = specialization.trim();
    }

    public String displayDoctorDetails() {
        return String.format("ID: %s | Dr. %s | Specialization: %s", doctorId, name, specialization);
    }

    public String toFileString() {
        return doctorId + "|" + name + "|" + specialization;
    }

    public static Doctor fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Doctor(parts[0], parts[1], parts[2]);
    }

    @Override
    public String toString() {
        return displayDoctorDetails();
    }
}
