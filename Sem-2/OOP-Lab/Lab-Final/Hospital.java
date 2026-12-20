import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Hospital {
    private HospitalRepository<Doctor> doctorRepo;
    private HospitalRepository<Patient> patientRepo;
    private List<Ward> wards;

    private FileStorageManager<Doctor> doctorStorage;
    private FileStorageManager<Patient> patientStorage;

    public Hospital() {
        doctorRepo = new HospitalRepository<Doctor>();
        patientRepo = new HospitalRepository<Patient>();
        wards = new ArrayList<>();

        doctorStorage = new FileStorageManager<Doctor>(
                "doctors.txt",
                Doctor::toFileString,
                Doctor::fromFileString);

        patientStorage = new FileStorageManager<Patient>(
                "patients.txt",
                Patient::toFileString,
                Patient::fromFileString);
    }

    // doctor operations
    public void addDoctor(Doctor doctor) {
        doctorRepo.add(doctor);
    }

    public boolean removeDoctor(String id) {
        return doctorRepo.remove(id);
    }

    public Doctor searchDoctor(String id) {
        return doctorRepo.searchById(id);
    }

    public void displayAllDoctors() {
        doctorRepo.displayAll();
    }

    // patient operations
    public void addPatient(Patient patient) {
        patientRepo.add(patient);
    }

    public boolean removePatient(String id) {
        return patientRepo.remove(id);
    }

    public Patient searchPatient(String id) {
        return patientRepo.searchById(id);
    }

    public void displayAllPatients() {
        patientRepo.displayAll();
    }

    // ward operations
    public void createWard(int wardNumber, String doctorId) {
        if (findWard(wardNumber) != null) {
            throw new IllegalArgumentException("Ward " + wardNumber + " already exists.");
        }
        Doctor doc = searchDoctor(doctorId);
        if (doc == null) {
            throw new IllegalArgumentException("Doctor not found with ID: " + doctorId);
        }
        wards.add(new Ward(wardNumber, doc));
    }

    public Ward findWard(int wardNumber) {
        for (Ward w : wards) {
            if (w.getWardNumber() == wardNumber) {
                return w;
            }
        }
        return null;
    }

    public void admitPatientToWard(int wardNumber, String patientId) {
        Ward w = findWard(wardNumber);
        if (w == null) {
            throw new IllegalArgumentException("Ward not found: " + wardNumber);
        }
        Patient p = searchPatient(patientId);
        if (p == null) {
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }
        w.admitPatient(p);
    }

    public boolean dischargePatientFromWard(int wardNumber, String patientId) {
        Ward w = findWard(wardNumber);
        if (w == null) {
            throw new IllegalArgumentException("Ward not found: " + wardNumber);
        }
        return w.dischargePatient(patientId);
    }

    public void displayAllWards() {
        if (wards.isEmpty()) {
            System.out.println("No wards created.");
            return;
        }
        for (Ward w : wards) {
            System.out.println(w);
        }
    }

    // Search & Reports
    public void searchPatientsByIllness(String illness) {
        boolean found = false;
        for (Patient p : patientRepo.getAll()) {
            if (p.getIllness().equalsIgnoreCase(illness.trim())) {
                System.out.println(p);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No patients found with illness: " + illness);
        }
    }

    public void displayEmergencyPatients() {
        boolean found = false;
        for (Patient p : patientRepo.getAll()) {
            if (p instanceof EmergencyPatient) {
                System.out.println(p);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No emergency patients found.");
        }
    }

    public void displaySummary() {
        System.out.println("Total Doctors: " + doctorRepo.count());
        System.out.println("Total Patients: " + patientRepo.count());
        System.out.println("Total Wards: " + wards.size());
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
