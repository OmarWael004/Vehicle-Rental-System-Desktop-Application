/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author hp
 */
package Data_Layer;
import Model_Layer.*;
import java.util.ArrayList;
public class MockDatabase {   
    private static MockDatabase instance;
    private Admin systemAdmin;
    private ArrayList<Customer> customers;
    private ArrayList<Payment> allPayments;
    private ArrayList<Booking> allBookings;
    private MockDatabase() {
        systemAdmin = new Admin("A001", "Admin", "1234");
        customers = new ArrayList<>();
        allPayments = new ArrayList<>();
        allBookings = new ArrayList<>();    
        // some pre-stored data
        systemAdmin.addVehicle(new Car("X5", "BMW", "V001", 100.0, true, 5, 3000, "SUV"));
        systemAdmin.addVehicle(new Car("Civic", "Honda", "V002", 60.0, true, 5, 1800, "Sedan"));    
        // Add a sample customer
        customers.add(new Customer("John Doe", "C001", "L-12345", "john@example.com"));    
        // Add sample booking for the customer
        Customer sampleCustomer = customers.get(0);
        Vehicle sampleVehicle = systemAdmin.getVehiclesList().get(0);
        Booking sampleBooking = new Booking(sampleCustomer, sampleVehicle, 
                                          java.time.LocalDate.now().minusDays(5), 
                                          java.time.LocalDate.now().minusDays(2));
        sampleBooking.confirmBooking();
        allBookings.add(sampleBooking);     
        // Add sample payment
        Payment samplePayment = new Payment("PAY-001", sampleBooking, "Credit Card", 0);
        samplePayment.processPayment();
        allPayments.add(samplePayment);     
       // Mark vehicle as rented
        sampleVehicle.rent();
    }
    public static MockDatabase getInstance() {
        if (instance == null) {
            instance = new MockDatabase();
        }
        return instance;
    }
    public Admin getSystemAdmin() { return systemAdmin; }
    public ArrayList<Payment> getAllPayments() { return allPayments; }
    public ArrayList<Booking> getAllBookings() { return allBookings; }
    public ArrayList<Customer> getCustomers() { return customers; }
    
    public void addBooking(Booking b) {
        allBookings.add(b);
    }  
    public void addPayment(Payment p) {
        allPayments.add(p);
    }  
    //  Add customer to database
    public void addCustomer(Customer c) {
        if (!customers.contains(c)) {
            customers.add(c);
        }
    }
}