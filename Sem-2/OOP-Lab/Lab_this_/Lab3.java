class Cart {
    double total = 0;

    Cart addItem(double price) {
        total += price;
        return this;
    }

    Cart applyDiscount(double percent) {
        total -= total * percent / 100;
        return this;
    }

    void checkout() {
        System.out.println("Total Amount to Pay: " + total);
    }
}

public class Lab3 {
    public static void main(String[] args) {
        Cart cart = new Cart();
        cart.addItem(200).addItem(300).applyDiscount(10).checkout();

        // method chaining to avoid this repeating calling
        // cart.addItem(300);
        // cart.applyDiscount(10);
        // cart.checkout();
    }
}