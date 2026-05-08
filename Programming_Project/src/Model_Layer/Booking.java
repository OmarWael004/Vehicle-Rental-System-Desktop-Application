/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model_Layer;
/**
 *
 * @author hp
 */
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class Booking implements Printable {
    private String bookingId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalCost;
    private Customer customer;
    private Vehicle vehicle;
    public Booking(Customer customer, Vehicle vehicle, LocalDate startDate, LocalDate endDate) {
        this.customer = customer;
        this.vehicle = vehicle;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalCost = vehicle.calculateCost((int) getDurationDays());
        this.bookingId = "BKG-" + System.currentTimeMillis();
    }
    public long getDurationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    public void confirmBooking() {
        vehicle.addBooking(this);
    }
    public void cancelBooking() {
        vehicle.removeBooking(this);
        vehicle.returnVehicle();
    }
    public String getBookingId() { return bookingId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getTotalCost() { return totalCost; }
    public String getCustomerName() { return customer.getCustomerName(); }
    public String getVehicleId() { return vehicle.getVehicleId(); }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    @Override
    public void printDetails() {
        System.out.println("Booking ID: " + bookingId + " for " + vehicle.getVehicleId() + 
                         ": " + startDate + " to " + endDate + " by " + customer.getCustomerName());
    }
}