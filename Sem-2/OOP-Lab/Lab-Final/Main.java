import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final String DOCTORS_FILE = "doctors.dat";
    private static final String PATIENTS_FILE = "patients.dat";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hospital hospital = new Hospital("City Care Hospital");
        FileStorageManager<Doctor> doctorStorage = new FileStorageManager<>(DOCTORS_FILE);
        FileStorageManager<Patient> patientStorage = new FileStorageManager<>(PATIENTS_FILE);

        // Load saved records on startup
        try {
            hospital.getDoctorRepo().setAll(doctorStorage.loadRecords());
            hospital.getPatientRepo().setAll(patientStorage.loadRecords());
            System.out.println("Loaded " + hospital.getDoctorRepo().count() + " doctors and "
                    + hospital.getPatientRepo().count() + " patients.");
        } catch (IOException e) {
            System.out.println("Error loading records: " + e.getMessage());
        }

        while (true) {
            System.out.println("\n=== " + hospital.getHospitalName() + " ===");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Add Patient");
            System.out.println("4. View All Patients (Polymorphism Demo)");
            System.out.println("5. Search Patient by ID");
            System.out.println("6. Create Ward & Assign Doctor");
            System.out.println("7. Admit Patient to Ward");
            System.out.println("8. Discharge Patient from Ward");
            System.out.println("9. View Ward Details");
            System.out.println("0. Save & Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Doctor ID: ");
                        String dId = sc.nextLine();
                        System.out.print("Name: ");
                        String dName = sc.nextLine();
                        System.out.print("Specialization: ");
                        String spec = sc.nextLine();
                        hospital.addDoctor(new Doctor(dId, dName, spec));
                        System.out.println("Doctor added.");
                        break;

                    case 2:
                        System.out.println("\n--- Doctors ---");
                        hospital.getDoctorRepo().displayAll();
                        break;

                    case 3:
                        System.out.print("Patient ID: ");
                        String pId = sc.nextLine();
                        System.out.print("Name: ");
                        String pName = sc.nextLine();
                        System.out.print("Age: ");
                        int age = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Illness: ");
                        String illness = sc.nextLine();
                        System.out.print("Category (1 = Regular, 2 = Emergency): ");
                        int cat = Integer.parseInt(sc.nextLine().trim());

                        Patient p;
                        if (cat == 2) {
                            System.out.print("Emergency Level (1-5): ");
                            int level = Integer.parseInt(sc.nextLine().trim());
                            p = new EmergencyPatient(pId, pName, age, illness, level);
                        } else if (cat == 1) {
                            p = new RegularPatient(pId, pName, age, illness);
                        } else {
                            System.out.println("Invalid category.");
                            break;
                        }
                        hospital.addPatient(p);
                        System.out.println("Patient registered.");
                        break;

                    case 4:
                        System.out.println("\n--- Registered Patients ---");
                        for (Patient pat : hospital.getPatientRepo().getAll()) {
                            // Runtime polymorphism / dynamic dispatch
                            System.out.println(pat.displayPatientDetails());
                        }
                        break;

                    case 5:
                        System.out.print("Enter Patient ID to search: ");
                        String searchId = sc.nextLine();
                        Patient found = hospital.searchById(searchId);
                        if (found != null) {
                            System.out.println(found.displayPatientDetails());
                        } else {
                            System.out.println("Patient not found.");
                        }
                        break;

                    case 6:
                        System.out.print("Ward Number: ");
                        int wNum = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Supervising Doctor ID: ");
                        String supId = sc.nextLine();
                        Doctor supDoc = hospital.findDoctorById(supId);
                        if (supDoc == null) {
                            System.out.println("Doctor not found.");
                            break;
                        }
                        hospital.addWard(new Ward(wNum, supDoc));
                        System.out.println("Ward " + wNum + " created.");
                        break;

                    case 7:
                        System.out.print("Ward Number: ");
                        int awNum = Integer.parseInt(sc.nextLine().trim());
                        Ward aWard = hospital.findWard(awNum);
                        if (aWard == null) {
                            System.out.println("Ward not found.");
                            break;
                        }
                        System.out.print("Patient ID: ");
                        String apId = sc.nextLine();
                        Patient aPat = hospital.searchById(apId);
                        if (aPat == null) {
                            System.out.println("Patient not found.");
                            break;
                        }
                        aWard.admitPatient(aPat);
                        System.out.println("Patient admitted to Ward " + awNum + ".");
                        break;

                    case 8:
                        System.out.print("Ward Number: ");
                        int dwNum = Integer.parseInt(sc.nextLine().trim());
                        Ward dWard = hospital.findWard(dwNum);
                        if (dWard == null) {
                            System.out.println("Ward not found.");
                            break;
                        }
                        System.out.print("Patient ID: ");
                        String dpId = sc.nextLine();
                        if (dWard.dischargePatient(dpId)) {
                            System.out.println("Patient discharged.");
                        } else {
                            System.out.println("Patient not found in this ward.");
                        }
                        break;

                    case 9:
                        System.out.println("\n--- Wards ---");
                        if (hospital.getWards().isEmpty()) {
                            System.out.println("No wards created.");
                        } else {
                            for (Ward w : hospital.getWards()) {
                                System.out.println(w);
                                for (Patient wp : w.getAdmittedPatients()) {
                                    System.out.println("  - " + wp.displayPatientDetails());
                                }
                            }
                        }
                        break;

                    case 0:
                        doctorStorage.saveRecords(hospital.getDoctorRepo().getAll());
                        patientStorage.saveRecords(hospital.getPatientRepo().getAll());
                        System.out.println("Records saved. Exiting...");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
