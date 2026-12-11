class Package {
    private String senderName;
    private String senderAddress;
    private String recipientName;
    private String recipientAddress;
    private double weight;
    private double costPerOunce;

    public Package(String senderName, String senderAddress, String recipientName, String recipientAddress,
            double weight, double costPerOunce) {
        this.senderName = senderName;
        this.senderAddress = senderAddress;
        this.recipientName = recipientName;
        this.recipientAddress = recipientAddress;
        this.weight = (weight > 0) ? weight : 0;
        this.costPerOunce = (costPerOunce > 0) ? costPerOunce : 0;
    }

    public double calculateCost() {
        return weight * costPerOunce;
    }
}

class TwoDayPackage extends Package {
    private double flatFee;

    public TwoDayPackage(String senderName, String senderAddress, String recipientName, String recipientAddress,
            double weight, double costPerOunce, double flatFee) {
        super(senderName, senderAddress, recipientName, recipientAddress, weight, costPerOunce);
        this.flatFee = flatFee;
    }

    @Override
    public double calculateCost() {
        return super.calculateCost() + flatFee;
    }
}

class OvernightPackage extends Package {
    private double additionalFee;

    public OvernightPackage(String senderName, String senderAddress, String recipientName, String recipientAddress,
            double weight, double costPerOunce, double additionalFee) {
        super(senderName, senderAddress, recipientName, recipientAddress, weight, costPerOunce);
        this.additionalFee = additionalFee;
    }

    @Override
    public double calculateCost() {
        return super.calculateCost() + additionalFee;
    }
}

public class LabTask1 {
    public static void main(String[] args) {
        Package[] packages = new Package[3];
        packages[0] = new Package("Ali", "Islamabad", "Ahmed", "Lahore", 10, 2);
        packages[1] = new TwoDayPackage("Sara", "Karachi", "Zara", "Islamabad", 10, 2, 5);
        packages[2] = new OvernightPackage("Usman", "Peshawar", "Bilal", "Quetta", 10, 2, 10);

        for (int i = 0; i < 3; i++) {
            System.out.println(packages[i].calculateCost());
        }
    }
}