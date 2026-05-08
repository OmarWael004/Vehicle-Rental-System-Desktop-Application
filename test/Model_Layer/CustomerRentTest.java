/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package Model_Layer;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import org.junit.Before;

public class CustomerRentTest {

    Customer customer1;
    Customer customer2;
    Car car1;
    Car car2;
    Admin admin1;

    @Before
    public void setup() {       //runs before every test
        customer1 = new Customer("John", "C001", "ABC 123", "john@test.com");
        customer2 = new Customer("Mark", "C002", "DEF 456", "mark@test.com");
        car1 = new Car("Civic", "Honda", "V001", 50.0, true, 5, 1800, "Sedan");
        car2 = new Car("Civic", "Honda", "V002", 45.0, false, 5, 1800, "Sedan");
        admin1 = new Admin("A001", "Admin1", "1234");
    }

    // Test 1: Customer can rent available vehicle
    @Test
    public void testRentAvailableVehicle() {
        customer1.rentVehicle(car1, 3);
        assertFalse(car1.isAvailable); //the car should be unavailable
    }

    // Test 2: Customer cannot rent unavailable vehicle
    @Test
    public void testCannotRentUnavailableVehicle() {
        assertFalse(car2.rent());
    }

    // Test 3: Rent from admin with vehicle list
    @Test
    public void testRentFromAdminList() {
        admin1.addVehicle(car1);
        customer1.rentVehicle(admin1, "V001", 3);
        assertFalse(car1.isAvailable);
    }

    // Test 4: Check admin adding vehicle 
    @Test
    public void testAddVehicle() {
        admin1.addVehicle(car1);
        assertTrue(car1.isAvailable());  //should return true  
    }

    // Test 5: Check admin adding vehicle and removing vehicle
    @Test
    public void testRemoveVehicle() {
        admin1.addVehicle(car1);
        assertTrue(admin1.removeVehicle(car1.getVehicleId()));  //should return true after removing the vehicle   
    }

    // Test 6: Check admin add and remove while renting
    @Test
    public void testRemoveVehicleWhileRenting() {
        admin1.addVehicle(car1);
        customer1.rentVehicle(admin1, "V001", 7);
        assertFalse(admin1.removeVehicle(car1.getVehicleId()));  //should return false as it is already rented  
    }

    // Test 7: Cannot find vehicle in admin list
    @Test
    public void testVehicleNotFound() {
        boolean isAvailable = customer1.checkVehicleAvailability(admin1, "V999");
        assertFalse(isAvailable);
    }
}
