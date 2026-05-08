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
public class Payment implements Printable {
    private String paymentId;
    private double amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String paymentStatus;
    private boolean isPaid;
    private Booking booking;
    public Payment(String paymentId, Booking booking, String paymentMethod, float discount) {
        this.paymentId = paymentId;
        this.booking = booking;
        this.amount = booking.getTotalCost() * (1 - discount);
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDate.now();
        this.paymentStatus = "PENDING";
        this.isPaid = false;
    }
    public void processPayment() {
        this.isPaid = true;
        this.paymentStatus = "PAID";
    }
    // Getters for TableView
    public String getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public boolean isPaid() { return isPaid; }
    @Override
    public void printDetails() {
        System.out.println("Payment " + paymentId + " status: " + paymentStatus);
    }
}