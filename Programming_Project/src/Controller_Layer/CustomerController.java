package Controller_Layer;
import Data_Layer.MockDatabase;
import Model_Layer.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class CustomerController {
    // Get our shared database instance - there's only one in the whole app
    private MockDatabase db = MockDatabase.getInstance();   
    private Customer currentCustomer;
    // When a new customer logs in, we create their profile
    public CustomerController(String name, String id) {
        // Create a customer with name, ID, license number (auto-generated), and email
        this.currentCustomer = new Customer(name, id, "L-" + id, name + "@mail.com");       
        // If this is a brand new customer, save them to the database
        if (!db.getCustomers().contains(currentCustomer)) {
            db.getCustomers().add(currentCustomer);
        }
    }
    // Get only cars that are ready to rent right now
    public ObservableList<Vehicle> getAvailableCars() {
        List<Vehicle> availableCars = new ArrayList<>();       
        // Look through ALL vehicles in the system
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            // Pick only ones that are: 1) Cars, and 2) Available
            if (v instanceof Car && v.isAvailable()) {
                availableCars.add(v);
            }
        }
        return FXCollections.observableArrayList(availableCars);
    }  
    // Get only vans that are ready to rent right now
    public ObservableList<Vehicle> getAvailableVans() {
        List<Vehicle> availableVans = new ArrayList<>();
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            // Pick only vans that are available
            if (v instanceof Van && v.isAvailable()) {
                availableVans.add(v);
            }
        }
        return FXCollections.observableArrayList(availableVans);
    }  
    // Get only bikes that are ready to rent right now
    public ObservableList<Vehicle> getAvailableBikes() {
        List<Vehicle> availableBikes = new ArrayList<>();
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            // Pick only bikes that are available
            if (v instanceof MotorBike && v.isAvailable()) {
                availableBikes.add(v);
            }
        }
        return FXCollections.observableArrayList(availableBikes);
    }    
    // Get every vehicle that's ready to rent (cars, vans, and bikes mixed together)
    public ObservableList<Vehicle> getAllAvailableVehicles() {
        List<Vehicle> available = new ArrayList<>();
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            // Don't care about type - just show anything available
            if (v.isAvailable()) {
                available.add(v);
            }
        }
        return FXCollections.observableArrayList(available);
    }
    // The main rental process - this is where the magic happens!
    public boolean processRental(Vehicle v, LocalDate start, LocalDate end, String paymentMethod) {
        // First, check if the vehicle is actually free during those dates
        if (!v.isAvailableBetween(start, end)) {
            showAlert("Unavailable", "Vehicle is not available for these dates.");
            return false; // Sorry, can't rent it!
        }
        // Create a booking record linking this customer to this vehicle
        Booking booking = new Booking(currentCustomer, v, start, end);    
        // Create a payment for this booking (unique ID based on current time)
        Payment payment = new Payment("PAY-" + System.currentTimeMillis(), booking, paymentMethod, 0);
        payment.processPayment(); 
        booking.confirmBooking(); 
        db.addBooking(booking);   
        db.addPayment(payment);  
        v.rent();                 
        //  confirmation message with all the details of the booking process
        String successMessage = "Vehicle rented successfully!\n\n" +
                               "Booking Details:\n" +
                               "Vehicle: " + v.getBrand() + " " + v.getModel() + "\n" +
                               "Vehicle Type: " + getVehicleType(v) + "\n" +
                               getVehicleSpecificDetails(v) + "\n" +
                               "Rental Period: " + start + " to " + end + "\n" +
                               "Total Days: " + booking.getDurationDays() + "\n" +
                               "Daily Rate: $" + String.format("%.2f", v.getPricePerDay()) + "\n" +
                               "Total Cost: $" + String.format("%.2f", payment.getAmount()) + "\n" +
                               "Payment Method: " + paymentMethod + "\n" +
                               "Payment Status: " + payment.getPaymentStatus();      
        // Show the success message to the customer
        showAlert("Booking Confirmed", successMessage);
        return true; // Success!
    }  
    //  Figure out what type of vehicle this is (Car, Van, or Bike)
    private String getVehicleType(Vehicle v) {
        if (v instanceof Car) return "Car";
        if (v instanceof Van) return "Van";
        if (v instanceof MotorBike) return "MotorBike";
        return "Unknown";
    }    
    //  Get special details about each vehicle type
    private String getVehicleSpecificDetails(Vehicle v) {
        if (v instanceof Car) {
            Car car = (Car) v;
            return "Category: " + car.getCategory() + "\n" +
                   "Seats: " + car.getNumSeats() + "\n" +
                   "Engine: " + car.getEngineCapacity() + "cc";
        } else if (v instanceof Van) {
            Van van = (Van) v;
            return "Load Capacity: " + van.getLoadCapacity() + "kg\n" +
                   "Seats: " + van.getNumSeats() + "\n" +
                   "Engine: " + van.getEngineCapacity() + "cc";
        } else if (v instanceof MotorBike) {
            MotorBike bike = (MotorBike) v;
            return "Bike Type: " + bike.getBikeType() + "\n" +
                   "Engine: " + bike.getEngineCapacity() + "cc\n" +
                   "Helmet Included: " + (bike.isIncludesHelmet() ? "Yes" : "No");
        }
        return "";
    }   
    // Get all bookings made by this specific customer
    public ObservableList<Booking> getMyBookings(String customerName) {
        List<Booking> myBookings = new ArrayList<>();        
       // Search through ALL bookings in the system
        for (Booking booking : db.getAllBookings()) {
            // Only keep the ones that belong to this customer
            if (booking.getCustomerName().equals(customerName)) {
                myBookings.add(booking);
            }
        }
        return FXCollections.observableArrayList(myBookings);
    }    
    // Count how many times this customer has rented vehicles
    public int getMyBookingsCount(String customerName) {
        int count = 0;
        for (Booking booking : db.getAllBookings()) {
            if (booking.getCustomerName().equals(customerName)) {
                count++; // Found another booking!
            }
        }
        return count;
    }    
    // Calculate how much money this customer has spent in total
    public double getMyTotalSpent(String customerName) {
        double total = 0;       
        // Look at every payment in the system
        for (Payment payment : db.getAllPayments()) {
            // For each payment, find if it's for this customer's booking
            for (Booking booking : db.getAllBookings()) {
                if (booking.getCustomerName().equals(customerName)) {
                    // Simple check: if payment amount matches booking cost, it's probably theirs
                    if (Math.abs(payment.getAmount() - booking.getTotalCost()) < 0.01) {
                        total += payment.getAmount(); // Add to their total spending
                        break;
                    }
                }
            }
        }
        return total;
    }
    //  show popup messages to the user
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait(); // Wait for user to click OK
    }    
    //  Get vehicles sorted properly (cheapest first, then by brand/model)
    public ObservableList<Vehicle> getSortedVehicles() {
        List<Vehicle> vehicles = new ArrayList<>(db.getSystemAdmin().getVehiclesList());
        Collections.sort(vehicles); // Uses Vehicle's compareTo() method we wrote
        return FXCollections.observableArrayList(vehicles);
    }
}   