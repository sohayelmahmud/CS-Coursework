interface Enumeration {
    public boolean hasNext(int index);

    public Object getNext(int index);
}

class NameCollection implements Enumeration {
    String[] names = new String[100];

    public NameCollection(String[] names) {
        for (int i = 0; i < names.length && i < 100; i++) {
            this.names[i] = names[i];
        }
    }

    @Override
    public boolean hasNext(int index) {
        return index >= 0 && index < names.length && names[index] != null;
    }

    @Override
    public Object getNext(int index) {
        if (hasNext(index)) {
            return names[index];
        }
        return null;
    }
}

public class LabTask4 {
    public static void main(String[] args) {
        String[] sampleNames = { "Sohayel", "Ali", "Ahmed", "Sara" };
        NameCollection collection = new NameCollection(sampleNames);

        int index = 0;
        while (collection.hasNext(index)) {
            System.out.println(collection.getNext(index));
            index++;
        }
    }
}