/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model_Layer;

/**
 *
 * @author hp
 */
public class Customer {
    private String name;
    private String customerId;
    private String licenseNumber;
    private String email;
    public Customer(){}
    public Customer(String name, String customerId, String licenseNumber, String email) {
        this.name = name;
        this.customerId = customerId;
        this.licenseNumber = licenseNumber;
        this.email = email;
    }
    public String getCustomerName() {
        return name;
    }
    public String getCustomerId() {
        return customerId;
    }
    public String getLicenseNumber() {
        return licenseNumber;
    }  
    public String getEmail() {
        return email;
    }
   public void displayVehicles(Admin a){
       System.out.println("The currently available vehicles are: "+ a.getVehiclesList());
   }
    public void rentVehicle(Vehicle v, int days){
        if(v.rent()){
            double cost =v.calculateCost(days);
            System.out.println("Vehicle rented by Customer "+getCustomerName()+" for " + days+" days. Total cost: " + cost);
        }
        else{
            System.out.println("Vehicle rental failed for Customer "+getCustomerName());
        }
    }
public boolean checkVehicleAvailability(Admin existingAdmin, String vehicleId) {
    for (Vehicle v : existingAdmin.getVehiclesList()) {
        if (v.getVehicleId().equals(vehicleId)) {
            return v.isAvailable;
        }
    }
    System.out.println("Vehicle not found in the system.");
    return false; 
} 
    public void rentVehicle(Admin existingAdmin, String vehicleId, int days) {
        for (Vehicle v : existingAdmin.getVehiclesList()) {
            if (v.getVehicleId().equals(vehicleId)) {
                if (v.rent()) {
                v.calculateCost(days);
                    System.out.println("Vehicle rented by Customer " + getCustomerName() );
                } else {
                    System.out.println("Vehicle rental failed for Customer " + getCustomerName());
                }
                return;
            }
        }
        System.out.println("Vehicle with ID " + vehicleId + " not found in the system.");
    }   
    //  Override equals to compare customers 
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer customer = (Customer) obj;
        return customerId.equals(customer.customerId) || name.equals(customer.name);
    }   
    @Override
    public int hashCode() {
        return customerId.hashCode();
    }
}