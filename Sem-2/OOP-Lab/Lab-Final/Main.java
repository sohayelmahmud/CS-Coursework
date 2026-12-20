import java.io.IOException;
import java.util.Scanner;

public class Main {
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
        while (choice != 16) {
            System.out.println("\n=== Hospital Management System ===");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Search Doctor");
            System.out.println("4. Remove Doctor");
            System.out.println("5. Add Patient");
            System.out.println("6. View All Patients");
            System.out.println("7. Search Patient");
            System.out.println("8. Remove Patient");
            System.out.println("9. Create Ward");
            System.out.println("10. View All Wards");
            System.out.println("11. Admit Patient to Ward");
            System.out.println("12. Discharge Patient from Ward");
            System.out.println("13. Search Patients by Illness");
            System.out.println("14. View Emergency Patients");
            System.out.println("15. View Hospital Summary");
            System.out.println("16. Save & Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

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
                        System.out.print("Patient Type (1 = Regular, 2 = Emergency): ");
                        int type = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Patient ID: ");
                        String pId = sc.nextLine();
                        System.out.print("Name: ");
                        String pName = sc.nextLine();
                        System.out.print("Age: ");
                        int age = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Illness: ");
                        String illness = sc.nextLine();

                        if (type == 1) {
                            hospital.addPatient(new RegularPatient(pId, pName, age, illness));
                        } else if (type == 2) {
                            System.out.print("Emergency Level (1-5): ");
                            int level = sc.nextInt();
                            sc.nextLine();
                            hospital.addPatient(new EmergencyPatient(pId, pName, age, illness, level));
                        } else {
                            System.out.println("Invalid patient type.");
                            break;
                        }
                        System.out.println("Patient added.");
                        break;

                    case 6:
                        hospital.displayAllPatients();
                        break;

                    case 7:
                        System.out.print("Enter Patient ID: ");
                        Patient p = hospital.searchPatient(sc.nextLine());
                        System.out.println(p != null ? p : "Patient not found.");
                        break;

                    case 8:
                        System.out.print("Enter Patient ID to remove: ");
                        boolean pRemoved = hospital.removePatient(sc.nextLine());
                        System.out.println(pRemoved ? "Patient removed." : "Patient not found.");
                        break;

                    case 9:
                        System.out.print("Ward Number: ");
                        int wNum = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Supervising Doctor ID: ");
                        String supDocId = sc.nextLine();
                        hospital.createWard(wNum, supDocId);
                        System.out.println("Ward created.");
                        break;

                    case 10:
                        hospital.displayAllWards();
                        break;

                    case 11:
                        System.out.print("Ward Number: ");
                        int admitWard = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Patient ID: ");
                        String admitPid = sc.nextLine();
                        hospital.admitPatientToWard(admitWard, admitPid);
                        System.out.println("Patient admitted.");
                        break;

                    case 12:
                        System.out.print("Ward Number: ");
                        int disWard = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Patient ID: ");
                        String disPid = sc.nextLine();
                        boolean discharged = hospital.dischargePatientFromWard(disWard, disPid);
                        System.out.println(discharged ? "Patient discharged." : "Patient not found in this ward.");
                        break;

                    case 13:
                        System.out.print("Enter Illness: ");
                        hospital.searchPatientsByIllness(sc.nextLine());
                        break;

                    case 14:
                        hospital.displayEmergencyPatients();
                        break;

                    case 15:
                        hospital.displaySummary();
                        break;

                    case 16:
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
