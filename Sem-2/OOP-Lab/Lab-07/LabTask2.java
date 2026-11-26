abstract class Simple {
    protected double num1;
    protected double num2;

    public Simple(double num1, double num2) {
        this.num1 = num1;
        this.num2 = num2;
    }

    public void add() {
        System.out.println("Addition: " + (num1 + num2));
    }

    public void sub() {
        System.out.println("Subtraction: " + (num1 - num2));
    }

    public void mul() {
        System.out.println("Multiplication: " + (num1 * num2));
    }

    public void div() {
        System.out.println("Division: " + (num1 / num2));
    }
}

class VerifiedSimple extends Simple {
    public VerifiedSimple(double num1, double num2) {
        super(num1, num2);
    }

    public void add() {
        if (num1 > 0 && num2 > 0) {
            super.add();
        } else {
            System.out.println("Error: Numbers must be greater than 0");
        }
    }

    public void sub() {
        if (num1 > 0 && num2 > 0) {
            super.sub();
        } else {
            System.out.println("Error: Numbers must be greater than 0");
        }
    }

    public void mul() {
        if (num1 > 0 && num2 > 0) {
            super.mul();
        } else {
            System.out.println("Error: Numbers must be greater than 0");
        }
    }

    public void div() {
        if (num1 > 0 && num2 > 0) {
            super.div();
        } else {
            System.out.println("Error: Numbers must be greater than 0");
        }
    }
}

public class LabTask2 {
    public static void main(String[] args) {
        VerifiedSimple obj1 = new VerifiedSimple(10, 5);
        obj1.add();
        obj1.sub();
        obj1.mul();
        obj1.div();

        VerifiedSimple obj2 = new VerifiedSimple(10, 0);
        obj2.add();
        obj2.sub();
        obj2.mul();
        obj2.div();
    }
}