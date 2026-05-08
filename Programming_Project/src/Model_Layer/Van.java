package Model_Layer;
public class Van extends Vehicle {
    private double loadCapacity;
    public Van(String model, String brand, String vehicleId, double pricePerDay, 
               boolean isAvailable, int numSeats, int engineCapacity, double loadCapacity) {
        super(model, brand, vehicleId, pricePerDay, isAvailable, numSeats, engineCapacity);
        this.loadCapacity = loadCapacity;
    }
    public double getLoadCapacity() { return loadCapacity; }
    public void setLoadCapacity(double loadCapacity) { this.loadCapacity = loadCapacity; }
    @Override
    public String toString() { 
        return brand + " " + model + " (" + vehicleId + ") - Load: " + loadCapacity + "kg" +
               " - Seats: " + numSeats + " - Engine: " + engineCapacity + "cc";
    }
}