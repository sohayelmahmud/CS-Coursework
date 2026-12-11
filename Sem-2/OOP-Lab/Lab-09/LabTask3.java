interface compare {
    boolean compareObjects(Object o);
}

class InventoryItem implements compare {
    private String name;
    private int uniqueItemID;

    public InventoryItem() {
        name = "";
        uniqueItemID = 0;
    }

    public InventoryItem(String name, int uniqueItemID) {
        this.name = name;
        this.uniqueItemID = uniqueItemID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getUniqueItemID() {
        return uniqueItemID;
    }

    public void setUniqueItemID(int uniqueItemID) {
        this.uniqueItemID = uniqueItemID;
    }

    @Override
    public boolean compareObjects(Object o) {
        if (o instanceof InventoryItem) {
            InventoryItem other = (InventoryItem) o;
            return this.uniqueItemID == other.uniqueItemID && this.name.equals(other.name);
        }
        return false;
    }
}

public class LabTask3 {
    public static void main(String[] args) {
        InventoryItem item1 = new InventoryItem("Laptop", 101);
        InventoryItem item2 = new InventoryItem();
        item2.setName("Laptop");
        item2.setUniqueItemID(101);

        InventoryItem item3 = new InventoryItem("Mouse", 102);

        System.out.println("item1 equals item2: " + item1.compareObjects(item2));
        System.out.println("item1 equals item3: " + item1.compareObjects(item3));
    }
}