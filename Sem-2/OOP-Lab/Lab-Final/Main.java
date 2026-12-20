import java.io.IOException;
import java.util.Scanner;

public class Main {

    // read a whole line and convert to number, ask again if not a number
    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hospital hospital = new Hospital();

        // Load existing data at startup
        try {
            hospital.loadAllData();
            System.out.println("Data loaded successfully.");
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }

        int choice = 0;
        while (choice != 18) {
            System.out.println("\n=== Hospital Management System ===");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Search Doctor");
            System.out.println("4. Remove Doctor");
            System.out.println("5. Update Doctor");
            System.out.println("6. Add Patient");
            System.out.println("7. View All Patients");
            System.out.println("8. Search Patient");
            System.out.println("9. Remove Patient");
            System.out.println("10. Update Patient");
            System.out.println("11. Create Ward");
            System.out.println("12. View All Wards");
            System.out.println("13. Admit Patient to Ward");
            System.out.println("14. Discharge Patient from Ward");
            System.out.println("15. View Patients in Ward");
            System.out.println("16. Search Patients by Illness");
            System.out.println("17. View Emergency Patients");
            System.out.println("18. Save & Exit");
            choice = readInt(sc, "Enter choice: ");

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
                        hospital.displayAllDoctors();
                        break;

                    case 3:
                        System.out.print("Enter Doctor ID: ");
                        Doctor d = hospital.searchDoctor(sc.nextLine());
                        System.out.println(d != null ? d : "Doctor not found.");
                        break;

                    case 4:
                        System.out.print("Enter Doctor ID to remove: ");
                        boolean dRemoved = hospital.removeDoctor(sc.nextLine());
                        System.out.println(dRemoved ? "Doctor removed." : "Doctor not found.");
                        break;

                    case 5:
                        System.out.print("Enter Doctor ID to update: ");
                        String updateDId = sc.nextLine();
                        System.out.print("New Name: ");
                        String newDName = sc.nextLine();
                        System.out.print("New Specialization: ");
                        String newSpec = sc.nextLine();
                        boolean dUpdated = hospital.updateDoctor(updateDId, newDName, newSpec);
                        System.out.println(dUpdated ? "Doctor updated." : "Doctor not found.");
                        break;

                    case 6:
                        int type = readInt(sc, "Patient Type (1 = Regular, 2 = Emergency): ");
                        System.out.print("Patient ID: ");
                        String pId = sc.nextLine();
                        System.out.print("Name: ");
                        String pName = sc.nextLine();
                        int age = readInt(sc, "Age: ");
                        System.out.print("Illness: ");
                        String illness = sc.nextLine();

                        if (type == 1) {
                            hospital.addPatient(new RegularPatient(pId, pName, age, illness));
                        } else if (type == 2) {
                            int level = readInt(sc, "Emergency Level (1-5): ");
                            hospital.addPatient(new EmergencyPatient(pId, pName, age, illness, level));
                        } else {
                            System.out.println("Invalid patient type.");
                            break;
                        }
                        System.out.println("Patient added.");
                        break;

                    case 7:
                        hospital.displayAllPatients();
                        break;

                    case 8:
                        System.out.print("Enter Patient ID: ");
                        Patient p = hospital.searchPatient(sc.nextLine());
                        System.out.println(p != null ? p : "Patient not found.");
                        break;

                    case 9:
                        System.out.print("Enter Patient ID to remove: ");
                        boolean pRemoved = hospital.removePatient(sc.nextLine());
                        System.out.println(pRemoved ? "Patient removed." : "Patient not found.");
                        break;

                    case 10:
                        System.out.print("Enter Patient ID to update: ");
                        String updatePId = sc.nextLine();
                        System.out.print("New Name: ");
                        String newPName = sc.nextLine();
                        int newAge = readInt(sc, "New Age: ");
                        System.out.print("New Illness: ");
                        String newIllness = sc.nextLine();
                        boolean pUpdated = hospital.updatePatient(updatePId, newPName, newAge, newIllness);
                        System.out.println(pUpdated ? "Patient updated." : "Patient not found.");
                        break;

                    case 11:
                        int wNum = readInt(sc, "Ward Number: ");
                        System.out.print("Supervising Doctor ID: ");
                        String supDocId = sc.nextLine();
                        hospital.createWard(wNum, supDocId);
                        System.out.println("Ward created.");
                        break;

                    case 12:
                        hospital.displayAllWards();
                        break;

                    case 13:
                        int admitWard = readInt(sc, "Ward Number: ");
                        System.out.print("Patient ID: ");
                        String admitPid = sc.nextLine();
                        hospital.admitPatientToWard(admitWard, admitPid);
                        System.out.println("Patient admitted.");
                        break;

                    case 14:
                        int disWard = readInt(sc, "Ward Number: ");
                        System.out.print("Patient ID: ");
                        String disPid = sc.nextLine();
                        boolean discharged = hospital.dischargePatientFromWard(disWard, disPid);
                        System.out.println(discharged ? "Patient discharged." : "Patient not found in this ward.");
                        break;

                    case 15:
                        int viewWard = readInt(sc, "Ward Number: ");
                        Ward ward = hospital.findWard(viewWard);
                        if (ward == null) {
                            System.out.println("Ward not found.");
                        } else if (ward.getAdmittedPatients().isEmpty()) {
                            System.out.println("No patients admitted in this ward.");
                        } else {
                            for (Patient admitted : ward.getAdmittedPatients()) {
                                System.out.println(admitted);
                            }
                        }
                        break;

                    case 16:
                        System.out.print("Enter Illness: ");
                        hospital.searchPatientsByIllness(sc.nextLine());
                        break;

                    case 17:
                        hospital.displayEmergencyPatients();
                        break;

                    case 18:
                        hospital.saveAllData();
                        System.out.println("Data saved. Exiting...");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }
}