class Course {
    String courseName;

    Course(Student s, String courseName) {
        this.courseName = courseName;
        System.out.println(s.name + " enrolled in " + courseName);
    }
}

class Student {
    String name;

    Student(String name) {
        this.name = name;
        Course c = new Course(this, "Object Oriented Programming");
        // composition
    }
}

public class Lab6 {
    public static void main(String[] args) {
        Student s1 = new Student("Ali");
    }
}