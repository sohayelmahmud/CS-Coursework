interface Trackable {
    String getTrackingStatus();

    default String getServicePolicy() {
        return "Trackable Policy: GPS updates every 6 hours.";
    }

    static boolean isValidTrackingId(String id) {
        return id != null && id.startsWith("TRK");
    }
}

interface Insurable {
    double calculateInsurance();

    default String getServicePolicy() {
        return "Insurable Policy: Covers damage up to $5000.";
    }
}

interface Notifiable {
    void sendNotification(String message);
}

@FunctionalInterface
interface CostAdjustment {
    double adjustCost(double originalCost);
}

abstract class Shipment implements Notifiable {
    protected String trackingId;
    protected double weight;
    protected double baseRate;

    public Shipment(String trackingId, double weight, double baseRate) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.baseRate = baseRate;
    }

    protected double calculateBaseCost() {
        return weight * baseRate;
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Notification [" + trackingId + "]: " + message);
    }

    public abstract double calculateDeliveryCost();
}

class InternationalShipment extends Shipment implements Trackable, Insurable {
    private double customsFee;

    public InternationalShipment(String trackingId, double weight, double baseRate, double customsFee) {
        super(trackingId, weight, baseRate);
        this.customsFee = customsFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return calculateBaseCost() + customsFee + calculateInsurance();
    }

    @Override
    public String getTrackingStatus() {
        return trackingId + ": Cleared customs, en route to destination.";
    }

    @Override
    public double calculateInsurance() {
        return calculateBaseCost() * 0.10;
    }

    // Resolving default-method conflict
    @Override
    public String getServicePolicy() {
        return Trackable.super.getServicePolicy() + " | " + Insurable.super.getServicePolicy();
    }
}

class ExpressShipment extends Shipment implements Trackable {
    private double priorityFee;

    public ExpressShipment(String trackingId, double weight, double baseRate, double priorityFee) {
        super(trackingId, weight, baseRate);
        this.priorityFee = priorityFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return calculateBaseCost() + priorityFee;
    }

    @Override
    public String getTrackingStatus() {
        return trackingId + ": Out for express delivery.";
    }
}

public class Part4Main {
    public static void main(String[] args) {
        // Static interface method
        System.out.println("Valid ID TRK301: " + Trackable.isValidTrackingId("TRK301"));

        InternationalShipment intl = new InternationalShipment("TRK301", 5.0, 10.0, 40.0);
        intl.sendNotification("Shipment created.");
        System.out.println(intl.getTrackingStatus());
        System.out.println(intl.getServicePolicy());

        double originalCost = intl.calculateDeliveryCost();
        System.out.println("Original Cost: " + originalCost);

        // Functional interface with Lambda expression (10% discount)
        CostAdjustment discount10Percent = cost -> cost * 0.90;
        System.out.println("Discounted Cost: " + discount10Percent.adjustCost(originalCost));
    }
}