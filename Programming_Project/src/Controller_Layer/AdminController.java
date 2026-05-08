package Controller_Layer;
import Data_Layer.MockDatabase;
import Model_Layer.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.scene.control.Alert;
public class AdminController {
    // Database instance (Singleton pattern )
    private MockDatabase db = MockDatabase.getInstance();  
    // Returns all vehicles as an ObservableList for the Table view
    public ObservableList<Vehicle> getVehicleList() {
        return FXCollections.observableArrayList(db.getSystemAdmin().getVehiclesList());
    }  
    // Returns only cars from the vehicle list
    public ObservableList<Vehicle> getCars() {
        List<Vehicle> cars = new ArrayList<>();
        // Filter vehicles by type: only include Car instances
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            if (v instanceof Car) {
                cars.add(v);
            }
        }
        return FXCollections.observableArrayList(cars);
    }
    // Returns only vans from the vehicle list
    public ObservableList<Vehicle> getVans() {
        List<Vehicle> vans = new ArrayList<>();
        // Filter vehicles by type: only include Van instances
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            if (v instanceof Van) {
                vans.add(v);
            }
        }
        return FXCollections.observableArrayList(vans);
    } 
    // Returns only bikes from the vehicle list
    public ObservableList<Vehicle> getBikes() {
        List<Vehicle> bikes = new ArrayList<>();
        // Filter vehicles by type: only include MotorBike instances
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            if (v instanceof MotorBike) {
                bikes.add(v);
            }
        }
        return FXCollections.observableArrayList(bikes);
    }   
    // Creates and adds a new Car to the database
    public void addCar(String brand, String model, String id, double price, 
                      int numSeats, int engineCapacity, String category) {
        // Create new Car object 
        Car newCar = new Car(model, brand, id, price, true, numSeats, engineCapacity, category);
        // Add to database by Admin
        db.getSystemAdmin().addVehicle(newCar);
        showAlert("Success", "Car added successfully!");
    }
    // Creates and adds a new Van to the database
    public void addVan(String brand, String model, String id, double price,
                      int numSeats, int engineCapacity, double loadCapacity) {
        // Create new Van object 
        Van newVan = new Van(model, brand, id, price, true, numSeats, engineCapacity, loadCapacity);
        // Add to database by Admin
        db.getSystemAdmin().addVehicle(newVan);
        showAlert("Success", "Van added successfully!");
    }
    
    // Creates and adds a new MotorBike to the database
    public void addBike(String brand, String model, String id, double price,
                       int engineCapacity, String bikeType, boolean includesHelmet) {
        // MotorBike has 2 seats by default (standard for motorcycles)
        MotorBike newBike = new MotorBike(model, brand, id, price, true, 2, 
                                         engineCapacity, bikeType, includesHelmet);
        // Add to database by Admin
        db.getSystemAdmin().addVehicle(newBike);
        showAlert("Success", "MotorBike added successfully!");
    }  
    // Removes a vehicle from the system
    public boolean removeVehicle(String vehicleId) {
        // Attempt to remove vehicle by Admin 
        boolean removed = db.getSystemAdmin().removeVehicle(vehicleId);
        if (removed) {
            showAlert("Success", "Vehicle removed successfully!");
        } else {
            // Removal will fail if vehicle is already rented
            showAlert("Error", "Vehicle cannot be removed (already rented out)");
        }
        return removed;
    } 
    // Updates vehicle properties 
    public void updateVehicle(String vehicleId, double newPrice, String... additionalParams) {
        // Find vehicle by ID
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle != null) {
            // Update price for any vehicle
            vehicle.setPricePerDay(newPrice); 
            if (vehicle instanceof Car && additionalParams.length > 0) {
                Car car = (Car) vehicle;
                car.setCategory(additionalParams[0]); 
            } else if (vehicle instanceof Van && additionalParams.length > 0) {
                Van van = (Van) vehicle;
                van.setLoadCapacity(Double.parseDouble(additionalParams[0])); 
            } else if (vehicle instanceof MotorBike && additionalParams.length > 1) {
                MotorBike bike = (MotorBike) vehicle;
                bike.setBikeType(additionalParams[0]); 
                bike.setIncludesHelmet(Boolean.parseBoolean(additionalParams[1]));
            }          
            showAlert("Success", "Vehicle updated successfully!");
        } else {
            showAlert("Error", "Vehicle not found!");
        }
    }
    // Helper method to find a vehicle by its ID
    private Vehicle findVehicleById(String vehicleId) {
        // Linear search through vehicle list
        for (Vehicle v : db.getSystemAdmin().getVehiclesList()) {
            if (v.getVehicleId().equals(vehicleId)) {
                return v;
            }
        }
        return null; // Vehicle not found
    }
    
    // Returns all bookings in the system
    public ObservableList<Booking> getAllBookings() {
        return FXCollections.observableArrayList(db.getAllBookings());
    }  
    // Returns all payments in the system
    public ObservableList<Payment> getAllPayments() {
        return FXCollections.observableArrayList(db.getAllPayments());
    }  
    // Calculates total revenue from all paid payments
    public String getTotalRevenue() {
        double total = 0;
        for (Payment payment : db.getAllPayments()) {
            if (payment.isPaid()) {
                total += payment.getAmount();
            }
        }
        return String.format("$%.2f", total); // Format as currency
    }  
    // Returns total number of rentals (bookings)
    public int getTotalRentals() {
        return db.getAllBookings().size();
    }   
    // Returns count of cars in the system
    public int getCarCount() {
        return getCars().size();
    }   
    // Returns count of vans in the system
    public int getVanCount() {
        return getVans().size();
    }    
    // Returns count of bikes in the system
    public int getBikeCount() {
        return getBikes().size();
    }   
    // Helper method to display alert messages to user
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }   
    //  Returns vehicles sorted using the Comparable interface implementation
    public ObservableList<Vehicle> getSortedVehicles() {
        // Create a copy of the vehicle list
        List<Vehicle> vehicles = new ArrayList<>(db.getSystemAdmin().getVehiclesList());
        // Sort using Vehicles compareTo() method
        Collections.sort(vehicles); 
        return FXCollections.observableArrayList(vehicles);
    }
}  