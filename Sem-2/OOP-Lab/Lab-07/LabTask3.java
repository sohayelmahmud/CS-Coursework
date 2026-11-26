abstract class Shape {
    protected int numberOfLines;
    protected String penColor;
    protected String fillColor;

    public Shape(int numberOfLines, String penColor, String fillColor) {
        this.numberOfLines = numberOfLines;
        this.penColor = penColor;
        this.fillColor = fillColor;
    }

    public abstract void draw();
}

class Circle extends Shape {
    public Circle(int numberOfLines, String penColor, String fillColor) {
        super(numberOfLines, penColor, fillColor);
    }

    public void draw() {
        System.out.println("Drawing a Circle with " + numberOfLines + " lines, Pen Color: " + penColor
                + ", Fill Color: " + fillColor);
    }
}

class Square extends Shape {
    public Square(int numberOfLines, String penColor, String fillColor) {
        super(numberOfLines, penColor, fillColor);
    }

    public void draw() {
        System.out.println("Drawing a Square with " + numberOfLines + " lines, Pen Color: " + penColor
                + ", Fill Color: " + fillColor);
    }
}

class Triangle extends Shape {
    public Triangle(int numberOfLines, String penColor, String fillColor) {
        super(numberOfLines, penColor, fillColor);
    }

    public void draw() {
        System.out.println("Drawing a Triangle with " + numberOfLines + " lines, Pen Color: " + penColor
                + ", Fill Color: " + fillColor);
    }
}

public class LabTask3 {
    public static void main(String[] args) {
        Circle circle = new Circle(1, "Black", "Red");
        Square square = new Square(4, "Blue", "Yellow");
        Triangle triangle = new Triangle(3, "Green", "White");

        circle.draw();
        square.draw();
        triangle.draw();
    }
}