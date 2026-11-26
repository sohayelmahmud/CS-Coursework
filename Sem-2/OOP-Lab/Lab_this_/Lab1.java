class Student {
    String name;
    int marks;

    Student(String name, int marks) {
        this.name = name; // 'this' refers to instance variable
        this.marks = marks;
    }

    // removed 'this' from this.mark and this.name which also works
    void calculateGrade() {
        if (marks >= 85)
            System.out.println(name + " got Grade A");
        else if (marks >= 70)
            System.out.println(name + " got Grade B");
        else
            System.out.println(name + " got Grade C");
    }
}

public class Lab1 {
    public static void main(String[] args) {
        Student s1 = new Student("Ali", 90);
        Student s2 = new Student("Sara", 72);
        s1.calculateGrade();
        s2.calculateGrade();
    }
}