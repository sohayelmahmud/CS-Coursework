import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PatientFileStorage implements Recordable<Patient> {
    private String filePath;

    public PatientFileStorage(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void saveRecords(List<Patient> records) throws IOException {
        PrintWriter out = new PrintWriter(filePath);
        for (Patient patient : records) {
            out.println(patient.toFileString());
        }
        out.close();
    }

    @Override
    public List<Patient> loadRecords() throws IOException {
        List<Patient> records = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return records;
        }

        Scanner sc = new Scanner(file);
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (!line.trim().isEmpty()) {
                try {
                    Patient patient = Patient.fromFileString(line);
                    if (patient != null) {
                        records.add(patient);
                    }
                } catch (Exception e) {
                    System.out.println("Skipping invalid line in " + filePath + ": " + line);
                }
            }
        }
        sc.close();
        return records;
    }
}
