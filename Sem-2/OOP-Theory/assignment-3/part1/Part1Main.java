import java.util.*;

class Shipment {
    protected String trackingId;
    protected double weight;
    protected double baseRate;

    public Shipment(String trackingId, double weight, double baseRate) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.baseRate = baseRate;
    }

    // overriden method
    public double calculateDeliveryCost() {
        return weight * baseRate;
    }

    // overloaded methods
    public void trackShipment() {
        System.out.println("Tracking ID: " + trackingId + " - In Transit");
    }

    public void trackShipment(String location) {
        System.out.println("Tracking ID: " + trackingId + " - Current Location: " + location);
    }
}

class FragileShipment extends Shipment {
    private double handlingFee;

    public FragileShipment(String trackingId, double weight, double baseRate, double handlingFee) {
        super(trackingId, weight, baseRate);
        this.handlingFee = handlingFee;
    }

    @Override
    public double calculateDeliveryCost() {
        return super.calculateDeliveryCost() + handlingFee;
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
        return super.calculateDeliveryCost() + customsFee;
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
        return super.calculateDeliveryCost() + priorityFee;
    }
}

public class Part1Main {
    public static void main(String[] args) {
        ArrayList<Shipment> shipments = new ArrayList<>();
        shipments.add(new FragileShipment("TRK101", 5.0, 10.0, 15.0));
        shipments.add(new InternationalShipment("TRK102", 5.0, 10.0, 50.0));
        shipments.add(new ExpressShipment("TRK103", 5.0, 10.0, 25.0));

        for (Shipment s : shipments) {
            s.trackShipment();
            System.out.println("Delivery Cost: " + s.calculateDeliveryCost());
        }

        shipments.get(1).trackShipment("Islamabad Airport");
    }
}