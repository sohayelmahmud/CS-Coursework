abstract class Movie {
    private String mpaaRating;
    private int idNumber;
    private String movieTitle;

    public Movie(String mpaaRating, int idNumber, String movieTitle) {
        this.mpaaRating = mpaaRating;
        this.idNumber = idNumber;
        this.movieTitle = movieTitle;
    }

    public String getMpaaRating() {
        return mpaaRating;
    }

    public void setMpaaRating(String mpaaRating) {
        this.mpaaRating = mpaaRating;
    }

    public int getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(int idNumber) {
        this.idNumber = idNumber;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public boolean equals(Object obj) {
        Movie other = (Movie) obj;
        return this.idNumber == other.idNumber;
    }

    public abstract double calcLateFees(int days);
}

class Action extends Movie {
    public Action(String mpaaRating, int idNumber, String movieTitle) {
        super(mpaaRating, idNumber, movieTitle);
    }

    public double calcLateFees(int days) {
        return 3.0 * days;
    }
}

class Comedy extends Movie {
    public Comedy(String mpaaRating, int idNumber, String movieTitle) {
        super(mpaaRating, idNumber, movieTitle);
    }

    public double calcLateFees(int days) {
        return 2.50 * days;
    }
}

class Drama extends Movie {
    public Drama(String mpaaRating, int idNumber, String movieTitle) {
        super(mpaaRating, idNumber, movieTitle);
    }

    public double calcLateFees(int days) {
        return 2.0 * days;
    }
}

public class LabTask1 {
    public static void main(String[] args) {
        Action action = new Action("PG-13", 101, "Inception");
        Comedy comedy = new Comedy("PG", 102, "The Mask");
        Drama drama = new Drama("R", 101, "The Godfather");

        System.out.println(action.calcLateFees(3));
        System.out.println(comedy.calcLateFees(3));
        System.out.println(drama.calcLateFees(3));

        System.out.println(action.equals(comedy));
        System.out.println(action.equals(drama));
    }
}