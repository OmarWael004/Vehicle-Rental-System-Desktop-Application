package Model_Layer;
import java.time.LocalDate;
import java.util.ArrayList;
public abstract class Vehicle implements Comparable<Vehicle> {
    // Basic vehicle information and these are common to all vehicles
    protected String model;        
    protected String brand;           
    protected String vehicleId;       
    protected double pricePerDay;     
    protected boolean isAvailable;    
    protected int numSeats;          
    protected int engineCapacity;     
    
    // All the bookings for this specific vehicle
    private ArrayList<Booking> bookings = new ArrayList<>();    
    public Vehicle() {}  
    // Main constructor to creates a vehicle with all its basic details
    public Vehicle(String model, String brand, String vehicleId, double pricePerDay, 
                   boolean isAvailable, int numSeats, int engineCapacity) {
        this.model = model;
        this.brand = brand;
        this.vehicleId = vehicleId;
        this.pricePerDay = pricePerDay;
        this.isAvailable = isAvailable;
        this.numSeats = numSeats;
        this.engineCapacity = engineCapacity;
    }
    public String getModel() { return model; }
    public String getBrand() { return brand; }
    public String getVehicleId() { return vehicleId; }
    public double getPricePerDay() { return pricePerDay; }
    public boolean isAvailable() { return isAvailable; }
    public int getNumSeats() { return numSeats; }
    public int getEngineCapacity() { return engineCapacity; }
    public ArrayList<Booking> getBookings() { return bookings; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }
    public void setIsAvailable(boolean isAvailable) { this.isAvailable = isAvailable; }
    public double calculateCost(int days) {
        return this.pricePerDay * days;  
    }
    public boolean rent() {
        if (isAvailable) {
            isAvailable = false;  
            return true;         
        }
        return false;             
    }
    public void returnVehicle() {
        isAvailable = true;  
    }
    // Check if this vehicle is free between two dates
    //  prevents double-booking
    public boolean isAvailableBetween(LocalDate start, LocalDate end) {
        // Look at all existing bookings for this vehicle
        for (Booking b : bookings) {
            // Check if the requested dates overlap with existing booking
            if (!(end.isBefore(b.getStartDate()) || start.isAfter(b.getEndDate()))) {
                return false;  // Dates overlap - NOT available!
            }
        }
        return true;  // No conflicts - it's available!
    }
    // Record a new booking for this vehicle
    public void addBooking(Booking booking) {
        bookings.add(booking);
    }
    
    public void removeBooking(Booking booking) {
        bookings.remove(booking);
    }    
    // sorting (Comparable Interface)    
    // This method defines how vehicles should be sorted automatically
   @Override
public int compareTo(Vehicle other) {
    if (this.brand == null && other.brand == null) {
    } else if (this.brand == null) {
        return -1;
    } else if (other.brand == null) {
        return 1;
    } else {
        int brandCompare = this.brand.compareToIgnoreCase(other.brand);
        if (brandCompare != 0) {
            return brandCompare;
        }
    }
    if (this.model == null && other.model == null) {
    } else if (this.model == null) {
        return -1;
    } else if (other.model == null) {
        return 1;
    } else {
        int modelCompare = this.model.compareToIgnoreCase(other.model);
        if (modelCompare != 0) {
            return modelCompare;
        }
    }
    return Double.compare(this.pricePerDay, other.pricePerDay);
}
    // Equality checking (equals and hashCode)   
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;           // Same object in memory
        if (obj == null || getClass() != obj.getClass()) return false; // Wrong type
        Vehicle vehicle = (Vehicle) obj;
        return vehicleId != null && vehicleId.equals(vehicle.vehicleId); // Same ID?
    }  
    // Generate a unique code for this vehicle (used by collections like HashMap)
    @Override
    public int hashCode() {
        return vehicleId != null ? vehicleId.hashCode() : 0;
    }
}  