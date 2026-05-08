/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package View_Layer;

import org.junit.Test;
import static org.junit.Assert.*;

public class AdminInputTest {

    //test1: NumberFormatException invalid input
    @Test
    public void testInvalidNumericInputThrowsNumberFormatException() {
        String invalidPrice = "abc";
        assertThrows(NumberFormatException.class, () -> {
            Double.parseDouble(invalidPrice);
        });
    }

    //test2: NumberFormatException no input
    @Test
    public void testEmptyNumericInputThrowsNumberFormatException() {
        String emptyPrice = "";
        assertThrows(NumberFormatException.class, () -> {
            Double.parseDouble(emptyPrice);
        });
    }

    //test3: NumberFormatException
    @Test
    public void testGenericExceptionCatch() {
        String nullPrice = null;
        assertThrows(Exception.class, () -> {
            Double.parseDouble(nullPrice); // throws NullPointerException
        });
    }
    
    
}
