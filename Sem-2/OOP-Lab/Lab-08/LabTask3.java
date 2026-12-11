abstract class convert {
    protected double val1;
    protected double val2;

    public convert(double val1) {
        this.val1 = val1;
    }

    public double getVal2() {
        return val2;
    }

    public abstract void compute();
}

class l_to_g extends convert {
    public l_to_g(double val1) {
        super(val1);
    }

    @Override
    public void compute() {
        val2 = val1 * 0.264172;
    }
}

class f_to_c extends convert {
    public f_to_c(double val1) {
        super(val1);
    }

    @Override
    public void compute() {
        val2 = (val1 - 32) * 5.0 / 9.0;
    }
}

class f_to_m extends convert {
    public f_to_m(double val1) {
        super(val1);
    }

    @Override
    public void compute() {
        val2 = val1 * 0.3048;
    }
}

public class LabTask3 {
    public static void main(String[] args) {
        convert[] c = new convert[3];
        c[0] = new l_to_g(10);
        c[1] = new f_to_c(98.6);
        c[2] = new f_to_m(10);

        for (int i = 0; i < 3; i++) {
            c[i].compute();
            System.out.println(c[i].getVal2());
        }
    }
}