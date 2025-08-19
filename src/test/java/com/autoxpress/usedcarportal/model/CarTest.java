package com.autoxpress.usedcarportal.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.Instant;

@DisplayName("Car Model Tests")
class CarTest {

    private Car car;
    private User owner;
    private Timestamp testTimestamp;

    @BeforeEach
    void setUp() {
        car = new Car();
        owner = new User();
        owner.setId(1L);
        owner.setUsername("carowner");
        testTimestamp = Timestamp.from(Instant.now());
    }

    @Test
    @DisplayName("Should create car with valid data")
    void testCarCreation() {
        // Arrange & Act
        car.setId(1L);
        car.setMake("Toyota");
        car.setModel("Camry");
        car.setRegistrationYear(2020);
        car.setPrice(25000.00);
        car.setImagePath("/images/car1.jpg");
        car.setActive(true);
        car.setUser(owner);
        car.setCreatedAt(testTimestamp);
        car.setUpdatedAt(testTimestamp);

        // Assert
        assertEquals(1L, car.getId());
        assertEquals("Toyota", car.getMake());
        assertEquals("Camry", car.getModel());
        assertEquals(2020, car.getRegistrationYear());
        assertEquals(25000.00, car.getPrice());
        assertEquals("/images/car1.jpg", car.getImagePath());
        assertTrue(car.isActive());
        assertEquals(owner, car.getUser());
        assertEquals(testTimestamp, car.getCreatedAt());
        assertEquals(testTimestamp, car.getUpdatedAt());
    }

    @Test
    @DisplayName("Should default to active status")
    void testCarDefaultActiveStatus() {
        // Car should be active by default
        assertTrue(car.isActive());
    }

    @Test
    @DisplayName("Should handle car deactivation")
    void testCarDeactivation() {
        car.setActive(true);
        assertTrue(car.isActive());
        
        car.setActive(false);
        assertFalse(car.isActive());
    }

    @Test
    @DisplayName("Should validate price handling")
    void testCarPriceValidation() {
        car.setPrice(15500.50);
        assertEquals(15500.50, car.getPrice());
        
        car.setPrice(0.0);
        assertEquals(0.0, car.getPrice());
        
        // Test very high price
        car.setPrice(999999.99);
        assertEquals(999999.99, car.getPrice());
    }

    @Test
    @DisplayName("Should validate registration year")
    void testCarRegistrationYear() {
        car.setRegistrationYear(2024);
        assertEquals(2024, car.getRegistrationYear());
        
        car.setRegistrationYear(1990);
        assertEquals(1990, car.getRegistrationYear());
    }

    @Test
    @DisplayName("Should handle null image path")
    void testCarWithNullImagePath() {
        car.setImagePath(null);
        assertNull(car.getImagePath());
        
        car.setImagePath("/path/to/image.jpg");
        assertEquals("/path/to/image.jpg", car.getImagePath());
    }

    @Test
    @DisplayName("Should maintain relationship with user")
    void testCarUserRelationship() {
        car.setUser(owner);
        assertEquals(owner, car.getUser());
        assertEquals(1L, car.getUser().getId());
        assertEquals("carowner", car.getUser().getUsername());
    }

    @Test
    @DisplayName("Should handle different car makes and models")
    void testDifferentCarMakesAndModels() {
        String[] makes = {"Honda", "Ford", "BMW", "Mercedes", "Audi"};
        String[] models = {"Civic", "Focus", "X5", "C-Class", "A4"};
        
        for (int i = 0; i < makes.length; i++) {
            car.setMake(makes[i]);
            car.setModel(models[i]);
            
            assertEquals(makes[i], car.getMake());
            assertEquals(models[i], car.getModel());
        }
    }
}