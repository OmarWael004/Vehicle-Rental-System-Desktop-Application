package Model_Layer;
public class Car extends Vehicle {
    private String category;
    public Car(String model, String brand, String vehicleId, double pricePerDay, 
               boolean isAvailable, int numSeats, int engineCapacity, String category) {
        super(model, brand, vehicleId, pricePerDay, isAvailable, numSeats, engineCapacity);
        this.category = category;
    }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }  
    @Override
    public String toString() { 
        return brand + " " + model + " (" + vehicleId + ") - " + category + 
               " - Seats: " + numSeats + " - Engine: " + engineCapacity + "cc";
    }
}