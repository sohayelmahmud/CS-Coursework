import java.util.ArrayList;
import java.util.List;

public class HospitalRepository<T extends Identifiable> implements Searchable<T> {
    private List<T> items;

    public HospitalRepository() {
        this.items = new ArrayList<>();
    }

    public void add(T item) {
        if (searchById(item.getId()) != null) {
            throw new IllegalArgumentException("Duplicate ID found: " + item.getId());
        }
        items.add(item);
    }

    public boolean remove(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equalsIgnoreCase(id)) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public T searchById(String id) {
        for (T item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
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
