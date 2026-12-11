abstract class Person {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public abstract boolean isOutstanding();
}

class Student extends Person {
    private double cgpa;

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    @Override
    public boolean isOutstanding() {
        return cgpa > 3.5;
    }
}

class Professor extends Person {
    private int numberOfPublications;

    public int getNumberOfPublications() {
        return numberOfPublications;
    }

    public void setNumberOfPublications(int numberOfPublications) {
        this.numberOfPublications = numberOfPublications;
    }

    @Override
    public boolean isOutstanding() {
        return numberOfPublications > 50;
    }
}

public class LabTask2 {
    public static void main(String[] args) {
        Person[] people = new Person[2];

        Student student = new Student();
        student.setName("Sohayel");
        student.setCgpa(3.8);

        Professor professor = new Professor();
        professor.setName("Dr. Ali");
        professor.setNumberOfPublications(100);

        people[0] = student;
        people[1] = professor;

        for (int i = 0; i < 2; i++) {
            System.out.println(people[i].isOutstanding());
        }
    }
}