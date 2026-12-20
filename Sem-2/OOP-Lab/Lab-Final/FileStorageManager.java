import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class FileStorageManager<T> implements Recordable<T> {
    private String filePath;
    private Function<T, String> objToTxt;
    private Function<String, T> txtToObj;

    public FileStorageManager(String filePath, Function<T, String> objToTxt, Function<String, T> txtToObj) {
        this.filePath = filePath;
        this.objToTxt = objToTxt;
        this.txtToObj = txtToObj;
    }

    @Override
    public void saveRecords(List<T> records) throws IOException {
        PrintWriter out = new PrintWriter(filePath);
        for (T record : records) {
            out.println(objToTxt.apply(record));
        }
        out.close();
    }

    @Override
    public List<T> loadRecords() throws IOException {
        List<T> records = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return records;
        }

        Scanner sc = new Scanner(file);
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (!line.trim().isEmpty()) {
                try {
                    T record = txtToObj.apply(line);
                    if (record != null) {
                        records.add(record);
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
