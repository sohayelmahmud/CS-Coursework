import java.util.ArrayList;

interface Trackable {
    String getTrackingStatus();

    default String getServicePolicy() {
        return "Trackable Policy: Real-time GPS updates enabled.";
    }

    static boolean isValidTrackingId(String id) {
        return id != null && id.matches("TRK\\d+");
    }
}

interface Insurable {
    double calculateInsurance();

    default String getServicePolicy() {
        return "Insurable Policy: Insured up to $5000.";
    }
}

interface Notifiable {
    void sendNotification(String message);
}

@FunctionalInterface
interface CostAdjustment {
    double adjustCost(double cost);
}

abstract class Shipment implements Notifiable {
    protected String trackingId;
    protected double weight;
    protected double baseRate;

    public Shipment(String trackingId, double weight, double baseRate) {
        if (!Trackable.isValidTrackingId(trackingId)) {
            throw new IllegalArgumentException("Invalid Tracking ID format: " + trackingId);
        }
        if (weight <= 0 || baseRate <= 0) {
            throw new IllegalArgumentException("Weight and base rate must be positive.");
        }
        this.trackingId = trackingId;
        this.weight = weight;
        this.baseRate = baseRate;
    }

    protected double calculateBaseCost() {
        return weight * baseRate;
    }

    public void displayInfo() {
        System.out.println("ID: " + trackingId + " | Weight: " + weight + "kg");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("[Notification -> " + trackingId + "]: " + message);
    }

    public abstract double calculateDeliveryCost();

    public abstract void processShipment();
}

class FragileShipment extends Shipment implements Insurable {
    private double handlingFee;

    public FragileShipment(String trackingId, double weight, double baseRate, double handlingFee) {
        super(trackingId, weight, baseRate);
        this.handlingFee = handlingFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return calculateBaseCost() + handlingFee + calculateInsurance();
    }

    @Override
    public void processShipment() {
        System.out.println(trackingId + ": Fragile protective packaging applied.");
    }

    @Override
    public double calculateInsurance() {
        return calculateBaseCost() * 0.05;
    }

    public void applySpecialHandling() {
        System.out.println(trackingId + ": Marked as Handle With Care.");
    }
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
    public void processShipment() {
        System.out.println(trackingId + ": International customs processing completed.");
    }

    @Override
    public String getTrackingStatus() {
        return trackingId + ": In international transit.";
    }

    @Override
    public double calculateInsurance() {
        return calculateBaseCost() * 0.10;
    }

    @Override
    public String getServicePolicy() {
        return Trackable.super.getServicePolicy() + " & " + Insurable.super.getServicePolicy();
    }

    public void prepareCustomsDocs() {
        System.out.println(trackingId + ": Customs declaration forms generated.");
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
    public void processShipment() {
        System.out.println(trackingId + ": Dispatched via priority air route.");
    }

    @Override
    public String getTrackingStatus() {
        return trackingId + ": Out for express delivery.";
    }

    public void enablePriorityProcessing() {
        System.out.println(trackingId + ": Priority sorting tag attached.");
    }
}

public class SmartLogisticsSystem {
    public static void main(String[] args) {
        ArrayList<Shipment> shipments = new ArrayList<>();

        // Test Case 1 & 2: Normal Execution & Different Shipment Types (Upcasting)
        shipments.add(new FragileShipment("TRK501", 4.0, 10.0, 15.0));
        shipments.add(new InternationalShipment("TRK502", 5.0, 10.0, 50.0));
        shipments.add(new ExpressShipment("TRK503", 2.0, 10.0, 20.0));

        CostAdjustment holidayDiscount = cost -> cost * 0.90;

        System.out.println("=== Polymorphic Processing ===");
        for (Shipment s : shipments) {
            s.displayInfo();
            s.processShipment();
            double cost = s.calculateDeliveryCost();
            System.out.println("Standard Cost: " + cost + " | Discounted: " + holidayDiscount.adjustCost(cost));
            s.sendNotification("Shipment processed.");

            // Safe downcasting with pattern matching
            if (s instanceof FragileShipment f) {
                f.applySpecialHandling();
            } else if (s instanceof InternationalShipment intl) {
                intl.prepareCustomsDocs();
                System.out.println("Policy: " + intl.getServicePolicy());
            } else if (s instanceof ExpressShipment ex) {
                ex.enablePriorityProcessing();
            }

            if (s instanceof Trackable t) {
                System.out.println("Tracking: " + t.getTrackingStatus());
            }
            System.out.println();
        }

        // Test Case 3: Invalid Downcasting Check
        System.out.println("=== Invalid Downcasting Test ===");
        try {
            Shipment invalidCastTest = shipments.get(0); // FragileShipment
            ExpressShipment wrong = (ExpressShipment) invalidCastTest;
            wrong.enablePriorityProcessing();
        } catch (ClassCastException e) {
            System.out.println("Caught expected exception: " + e.getClass().getSimpleName());
        }
    }
}