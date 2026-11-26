class Member {
    String name;
    int tasksCompleted;

    Member(String name, int tasksCompleted) {
        this.name = name;
        this.tasksCompleted = tasksCompleted;
    }

    void compare(Member m) {
        // 'this.' means current object & 'm.' means passed object
        if (this.tasksCompleted > m.tasksCompleted)
            System.out.println(this.name + " is more productive than " + m.name);
        else if (this.tasksCompleted < m.tasksCompleted)
            System.out.println(m.name + " is more productive than " + this.name);
        else
            System.out.println(this.name + " and " + m.name + " are equally productive.");
    }
}

public class Lab4 {
    public static void main(String[] args) {
        Member m1 = new Member("Ali", 5);
        Member m2 = new Member("Sara", 7);
        m1.compare(m2);
    }
}