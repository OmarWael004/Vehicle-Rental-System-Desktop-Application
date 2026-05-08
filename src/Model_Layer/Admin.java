package Model_Layer;
import java.util.ArrayList;
public class Admin {
    private String adminId;
    private String name;
    private String password;
    private ArrayList<Vehicle> vehiclesList;  // The fleet - all vehicles we own 
    public Admin(){
         this.vehiclesList=new ArrayList<Vehicle>();
    }  
    // Main constructor - creates admin with ID, name, password, and empty fleet
    public Admin(String adminId,String name, String password){
        this.adminId=adminId;
        this.name=name;
        this.password=password;
        this.vehiclesList=new ArrayList<Vehicle>();
    }
    // Add a new vehicle to our rental fleet
    public void addVehicle(Vehicle v){
           vehiclesList.add(v);  // Just add it to the list
           System.out.println("Vehicle added successfully");
           System.out.println("Vehicle "+v.getVehicleId()+" has been added");
    }
    // Remove a vehicle from the fleet (but only if it's not currently rented!)
    public boolean removeVehicle(String vehicleId){
        // Search through all vehicles to find the right one
        for(Vehicle v : vehiclesList){
            if(v.getVehicleId().equals(vehicleId)){
                // Safety check: can't remove a vehicle someone is currently renting
                if(v.isAvailable()){ 
                    System.out.println("Remove vehicle from garage?");
                    vehiclesList.remove(v); 
                    System.out.println("Vehicle with ID "+ vehicleId +" removed successfully");
                    return true; 
                }
                else{                
                    System.out.println("Vehicle can't be removed, already rented out");
                    return false;
                }
            }
        }      
        System.out.println("Vehicle ID not found");
        return false;
    }    
    // Change the rental price of a specific vehicle
    public void updatePrice(String vehicleId, double newPrice){
        for(Vehicle v : vehiclesList ){
            if(v.getVehicleId().equals(vehicleId)){
                v.pricePerDay= newPrice;  
                System.out.println("The price for vehicle "+ vehicleId +" is updated to " + newPrice + " successfully");
                return;  
            }       
        }
        System.out.println("Vehicle ID not found"); 
    }
    // Show all vehicles in our fleet 
    public void displayVehicles(){
        System.out.println("The vehicles list currently contains "+ vehiclesList);
    }
    // Getter for the vehicle list - other classes need to see our fleet
    public ArrayList<Vehicle> getVehiclesList() {
        return this.vehiclesList; 
    }
    // Show all bookings for all vehicles in our fleet
    public void displayBookings(){
        System.out.println("The bookings list currently contains :");
        for (Vehicle v : vehiclesList){  
            for(Booking b: v.getBookings()){
                b.printDetails();  
            }
         }
    }
}  