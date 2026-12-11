
import java.util.*;

abstract class Shipment {
    protected String trackingId;
    protected double weight;
    protected double baseRate;

    public Shipment(String trackingId, double weight, double baseRate) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.baseRate = baseRate;
    }

    // Concrete method: eliminates duplicate base cost calculation in subclasses
    protected double calculateBaseCost() {
        return weight * baseRate;
    }

    // Concrete method: shared behavior across all shipments
    public void displayShipmentInfo() {
        System.out.println("Tracking ID: " + trackingId + " | Weight: " + weight + " kg");
    }

    // Abstract methods: must be implemented by subclasses
    public abstract double calculateDeliveryCost();

    public abstract void processShipment();
}

class FragileShipment extends Shipment {
    private double handlingFee;

    public FragileShipment(String trackingId, double weight, double baseRate, double handlingFee) {
        super(trackingId, weight, baseRate);
        this.handlingFee = handlingFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return calculateBaseCost() + handlingFee;
    }

    @Override
    public void processShipment() {
        System.out.println(trackingId + ": Applying bubble wrap and fragile handling.");
    }
}

class InternationalShipment extends Shipment {
    private double customsFee;

    public InternationalShipment(String trackingId, double weight, double baseRate, double customsFee) {
        super(trackingId, weight, baseRate);
        this.customsFee = customsFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return calculateBaseCost() + customsFee;
    }

    @Override
    public void processShipment() {
        System.out.println(trackingId + ": Verifying customs clearance documents.");
    }
}

class ExpressShipment extends Shipment {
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
        System.out.println(trackingId + ": Routing through priority air freight.");
    }
}

public class Part3Main {
    public static void main(String[] args) {
        ArrayList<Shipment> shipments = new ArrayList<>();
        shipments.add(new FragileShipment("TRK201", 4.0, 10.0, 15.0));
        shipments.add(new InternationalShipment("TRK202", 4.0, 10.0, 50.0));
        shipments.add(new ExpressShipment("TRK203", 4.0, 10.0, 25.0));

        for (Shipment s : shipments) {
            s.displayShipmentInfo();
            s.processShipment();
            System.out.println("Total Cost: " + s.calculateDeliveryCost());
        }
    }
}