import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorageManager<T> implements Recordable<T> {
    private String filePath;

    public FileStorageManager(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void saveRecords(List<T> records) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(new ArrayList<>(records));
        } catch (IOException e) {
            throw new IOException("Failed to save records to " + filePath + ": " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<T> loadRecords() throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return new ArrayList<>(); // ফাইল না থাকলে খালি লিস্ট রিটার্ন করবে
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (ClassNotFoundException | IOException e) {
            System.err.println("Warning: Could not read " + filePath + " (" + e.getMessage() + ").");
            return new ArrayList<>();
        }
    }
}
