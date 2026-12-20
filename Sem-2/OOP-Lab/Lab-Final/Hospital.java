import java.util.ArrayList;
import java.util.List;

public class Hospital implements Searchable<Patient> {
    private String hospitalName;
    private HospitalRepository<Doctor> doctorRepo;
    private HospitalRepository<Patient> patientRepo;
    private List<Ward> wards;

    public Hospital(String hospitalName) {
        this.hospitalName = hospitalName;
        this.doctorRepo = new HospitalRepository<>(Doctor::getDoctorId);
        this.patientRepo = new HospitalRepository<>(Patient::getPatientId);
        this.wards = new ArrayList<>();
    }

    // Doctor
    public void addDoctor(Doctor doctor) {
        doctorRepo.add(doctor);
    }

    public Doctor findDoctorById(String id) {
        return doctorRepo.search(id);
    }

    // Patient
    public void addPatient(Patient patient) {
        patientRepo.add(patient);
    }

    @Override
    public Patient searchById(String patientId) {
        return patientRepo.search(patientId);
    }

    // Ward
    public void addWard(Ward ward) {
        for (Ward w : wards) {
            if (w.getWardNumber() == ward.getWardNumber()) {
                throw new IllegalArgumentException("Ward " + ward.getWardNumber() + " already exists.");
            }
        }
        wards.add(ward);
    }

    public Ward findWard(int wardNumber) {
        for (Ward w : wards) {
            if (w.getWardNumber() == wardNumber) {
                return w;
            }
        }
        return null;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public HospitalRepository<Doctor> getDoctorRepo() {
        return doctorRepo;
    }

    public HospitalRepository<Patient> getPatientRepo() {
        return patientRepo;
    }

    public List<Ward> getWards() {
        return wards;
    }
}
