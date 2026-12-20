import java.io.IOException;
import java.util.List;

public interface Recordable<T> {
    void saveRecords(List<T> records) throws IOException;

    List<T> loadRecords() throws IOException;
}
