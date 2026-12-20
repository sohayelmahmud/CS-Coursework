import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DoctorFileStorage implements Recordable<Doctor> {
    private String filePath;

    public DoctorFileStorage(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void saveRecords(List<Doctor> records) throws IOException {
        PrintWriter out = new PrintWriter(filePath);
        for (Doctor doctor : records) {
            out.println(doctor.toFileString());
        }
        out.close();
    }

    @Override
    public List<Doctor> loadRecords() throws IOException {
        List<Doctor> records = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return records;
        }

        Scanner sc = new Scanner(file);
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (!line.trim().isEmpty()) {
                try {
                    records.add(Doctor.fromFileString(line));
                } catch (Exception e) {
                    System.out.println("Skipping invalid line in " + filePath + ": " + line);
                }
            }
        }
        sc.close();
        return records;
    }
}
