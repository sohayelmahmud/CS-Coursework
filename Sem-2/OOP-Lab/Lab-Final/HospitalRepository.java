import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class HospitalRepository<T> {
    private List<T> items;
    private Function<T, String> idExtractor;

    public HospitalRepository(Function<T, String> idExtractor) {
        this.items = new ArrayList<>();
        this.idExtractor = idExtractor;
    }

    public void add(T item) {
        String id = idExtractor.apply(item);
        if (search(id) != null) {
            throw new IllegalArgumentException("Duplicate ID found: " + id);
        }
        items.add(item);
    }

    public boolean remove(String id) {
        return items.removeIf(item -> idExtractor.apply(item).equalsIgnoreCase(id));
    }

    public T search(String id) {
        for (T item : items) {
            if (idExtractor.apply(item).equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    public void displayAll() {
        if (items.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (T item : items) {
            System.out.println(item);
        }
    }

    public int count() {
        return items.size();
    }

    public List<T> getAll() {
        return items;
    }

    public void setAll(List<T> items) {
        this.items = items;
    }
}
