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

    public double calculateDeliveryCost() {
        return weight * baseRate;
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

    public void applySpecialHandling() {
        System.out.println(trackingId + ": Special fragile handling applied.");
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

    public void prepareCustomsDocs() {
        System.out.println(trackingId + ": Customs documentation prepared.");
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

    public void enablePriorityProcessing() {
        System.out.println(trackingId + ": Priority processing enabled.");
    }
}

public class Part2Main {
    public static void main(String[] args) {
        // 1. Implicit Upcasting
        Shipment s1 = new FragileShipment("TRK101", 5.0, 10.0, 15.0);
        Shipment s2 = new InternationalShipment("TRK102", 5.0, 10.0, 50.0);
        Shipment s3 = new ExpressShipment("TRK103", 5.0, 10.0, 25.0);

        // 2. Explicit Downcasting
        InternationalShipment intlObj = (InternationalShipment) s2;
        intlObj.prepareCustomsDocs();

        // 3. Unsafe Casting (Produces ClassCastException)
        try {
            InternationalShipment wrongCast = (InternationalShipment) s1;
            wrongCast.prepareCustomsDocs();
        } catch (ClassCastException e) {
            System.out.println("Exception caught: " + e);
        }

        // 4. Safe Downcasting using instanceof with Pattern Matching
        ArrayList<Shipment> list = new ArrayList<>();
        list.add(s1);
        list.add(s2);
        list.add(s3);

        for (Shipment s : list) {
            if (s instanceof FragileShipment f) {
                f.applySpecialHandling();
            } else if (s instanceof InternationalShipment i) {
                i.prepareCustomsDocs();
            } else if (s instanceof ExpressShipment ex) {
                ex.enablePriorityProcessing();
            }
        }
    }
}