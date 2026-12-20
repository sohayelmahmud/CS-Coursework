import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Hospital {
    private HospitalRepository<Doctor> doctorRepo;
    private HospitalRepository<Patient> patientRepo;
    private List<Ward> wards;

    private DoctorFileStorage doctorStorage;
    private PatientFileStorage patientStorage;

    public Hospital() {
        doctorRepo = new HospitalRepository<Doctor>();
        patientRepo = new HospitalRepository<Patient>();
        wards = new ArrayList<>();

        doctorStorage = new DoctorFileStorage("doctors.txt");
        patientStorage = new PatientFileStorage("patients.txt");
    }

    // save after every change, so data is not lost if program closes suddenly
    private void saveQuietly() {
        try {
            saveAllData();
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // doctor operations
    public void addDoctor(Doctor doctor) {
        doctorRepo.add(doctor);
        saveQuietly();
    }

    public boolean removeDoctor(String id) {
        for (Ward w : wards) {
            if (w.getSupervisingDoctor().getDoctorId().equalsIgnoreCase(id)) {
                throw new IllegalStateException(
                        "Doctor supervises Ward " + w.getWardNumber() + ". Assign another doctor first.");
            }
        }
        boolean removed = doctorRepo.remove(id);
        if (removed) {
            saveQuietly();
        }
        return removed;
    }

    public boolean updateDoctor(String id, String name, String specialization) {
        Doctor doctor = searchDoctor(id);
        if (doctor == null) {
            return false;
        }
        doctor.setName(name);
        doctor.setSpecialization(specialization);
        saveQuietly();
        return true;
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
        saveQuietly();
    }

    public boolean removePatient(String id) {
        boolean removed = patientRepo.remove(id);
        if (removed) {
            for (Ward w : wards) {
                w.dischargePatient(id);
            }
            saveQuietly();
        }
        return removed;
    }

    public boolean updatePatient(String id, String name, int age, String illness) {
        Patient patient = searchPatient(id);
        if (patient == null) {
            return false;
        }
        patient.setName(name);
        patient.setAge(age);
        patient.setIllness(illness);
        saveQuietly();
        return true;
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
        for (Ward ward : wards) {
            if (ward.findPatientById(patientId) != null) {
                throw new IllegalStateException(
                        "Patient already admitted in Ward " + ward.getWardNumber() + ".");
            }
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