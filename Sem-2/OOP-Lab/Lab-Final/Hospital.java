import java.io.IOException;
import java.util.List;

public class Hospital {
    private HospitalRepository<Doctor> doctorRepo;
    private HospitalRepository<Patient> patientRepo;

    private FileStorageManager<Doctor> doctorStorage;
    private FileStorageManager<Patient> patientStorage;

    public Hospital() {
        doctorRepo = new HospitalRepository<Doctor>();
        patientRepo = new HospitalRepository<Patient>();

        doctorStorage = new FileStorageManager<Doctor>(
                "doctors.txt",
                Doctor::toFileString,
                Doctor::fromFileString);

        patientStorage = new FileStorageManager<Patient>(
                "patients.txt",
                Patient::toFileString,
                Patient::fromFileString);
    }

    // Doctor operations
    public void addDoctor(Doctor doctor) {
        doctorRepo.add(doctor);
    }

    public boolean removeDoctor(String id) {
        return doctorRepo.remove(id);
    }

    public Doctor searchDoctor(String id) {
        return doctorRepo.search(id);
    }

    public void displayAllDoctors() {
        doctorRepo.displayAll();
    }

    // Patient operations
    public void addPatient(Patient patient) {
        patientRepo.add(patient);
    }

    public boolean removePatient(String id) {
        return patientRepo.remove(id);
    }

    public Patient searchPatient(String id) {
        return patientRepo.search(id);
    }

    public void displayAllPatients() {
        patientRepo.displayAll();
    }

    // File operations
    public void saveAllData() throws IOException {
        doctorStorage.saveRecords(doctorRepo.getAll());
        patientStorage.saveRecords(patientRepo.getAll());
    }

    public void loadAllData() throws IOException {
        List<Doctor> doctors = doctorStorage.loadRecords();
        doctorRepo.setAll(doctors);

        List<Patient> patients = patientStorage.loadRecords();
        patientRepo.setAll(patients);
    }
}
