class Library {
    int availableBooks = 3;

    // this method needs to be before borrowBooks()
    void showAvailableBooks() {
        System.out.println("Books remaining: " + availableBooks);
    }

    void borrowBook() {
        if (availableBooks > 0) {
            availableBooks--;
            showAvailableBooks();
            // removed 'this' from this.showAvailableBooks(), but working
        } else {
            System.out.println("No books available to borrow.");
        }
    }
}

public class Lab5 {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.borrowBook();
        lib.borrowBook();
        lib.borrowBook();
        lib.borrowBook();
    }
}