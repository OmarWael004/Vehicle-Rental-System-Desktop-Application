package Model_Layer;
public class MotorBike extends Vehicle {
    private String bikeType;
    private boolean includesHelmet;
    public MotorBike(String model, String brand, String vehicleId, double pricePerDay, 
                     boolean isAvailable, int numSeats, int engineCapacity, 
                     String bikeType, boolean includesHelmet) {
        super(model, brand, vehicleId, pricePerDay, isAvailable, numSeats, engineCapacity);
        this.bikeType = bikeType;
        this.includesHelmet = includesHelmet;
    }
    public String getBikeType() { return bikeType; }
    public boolean isIncludesHelmet() { return includesHelmet; }   
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }
    public void setIncludesHelmet(boolean includesHelmet) { this.includesHelmet = includesHelmet; }
    @Override
    public String toString() { 
        return brand + " " + model + " (" + vehicleId + ") - " + bikeType +
               " - Engine: " + engineCapacity + "cc - Helmet: " + 
               (includesHelmet ? "Yes" : "No");
    }
}