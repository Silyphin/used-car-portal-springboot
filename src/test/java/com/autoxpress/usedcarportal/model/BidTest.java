package com.autoxpress.usedcarportal.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.Instant;

@DisplayName("Bid Model Tests")
class BidTest {

    private Bid bid;
    private User bidder;
    private Car car;
    private Timestamp testTimestamp;

    @BeforeEach
    void setUp() {
        bid = new Bid();
        bidder = new User();
        car = new Car();
        testTimestamp = Timestamp.from(Instant.now());
        
        // Set up test bidder
        bidder.setId(1L);
        bidder.setUsername("bidder1");
        
        // Set up test car
        car.setId(1L);
        car.setMake("Honda");
        car.setModel("Accord");
        car.setPrice(20000.00);
    }

    @Test
    @DisplayName("Should create bid with valid data")
    void testBidCreation() {
        // Arrange & Act
        bid.setId(1L);
        bid.setAmount(18000.00);
        bid.setStatus("PENDING");
        bid.setBidder(bidder);
        bid.setCar(car);
        bid.setCreatedAt(testTimestamp);
        bid.setUpdatedAt(testTimestamp);

        // Assert
        assertEquals(1L, bid.getId());
        assertEquals(18000.00, bid.getAmount());
        assertEquals("PENDING", bid.getStatus());
        assertEquals(bidder, bid.getBidder());
        assertEquals(car, bid.getCar());
        assertEquals(testTimestamp, bid.getCreatedAt());
        assertEquals(testTimestamp, bid.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle different bid statuses")
    void testBidStatusChanges() {
        String[] statuses = {"PENDING", "ACCEPTED", "REJECTED", "COUNTER_OFFERED"};
        
        for (String status : statuses) {
            bid.setStatus(status);
            assertEquals(status, bid.getStatus());
        }
    }

    @Test
    @DisplayName("Should validate bid amounts")
    void testBidAmountValidation() {
        // Test various bid amounts
        bid.setAmount(15000.00);
        assertEquals(15000.00, bid.getAmount());
        
        bid.setAmount(25000.50);
        assertEquals(25000.50, bid.getAmount());
        
        bid.setAmount(0.0);
        assertEquals(0.0, bid.getAmount());
        
        // Test decimal precision
        bid.setAmount(19999.99);
        assertEquals(19999.99, bid.getAmount());
    }

    @Test
    @DisplayName("Should maintain relationships with bidder and car")
    void testBidRelationships() {
        bid.setBidder(bidder);
        bid.setCar(car);

        assertEquals(bidder, bid.getBidder());
        assertEquals(car, bid.getCar());
        assertEquals(1L, bid.getBidder().getId());
        assertEquals(1L, bid.getCar().getId());
        assertEquals("bidder1", bid.getBidder().getUsername());
        assertEquals("Honda", bid.getCar().getMake());
    }

    @Test
    @DisplayName("Should handle bid amount comparisons")
    void testBidAmountComparisons() {
        double carPrice = 20000.00;
        car.setPrice(carPrice);
        
        // Bid below asking price
        bid.setAmount(18000.00);
        assertTrue(bid.getAmount() < car.getPrice());
        
        // Bid at asking price
        bid.setAmount(20000.00);
        assertEquals(bid.getAmount(), car.getPrice());
        
        // Bid above asking price
        bid.setAmount(22000.00);
        assertTrue(bid.getAmount() > car.getPrice());
    }

    @Test
    @DisplayName("Should handle timestamp updates")
    void testBidTimestampUpdates() {
        Timestamp createdTime = Timestamp.from(Instant.now().minusSeconds(3600)); // 1 hour ago
        Timestamp updatedTime = Timestamp.from(Instant.now());
        
        bid.setCreatedAt(createdTime);
        bid.setUpdatedAt(updatedTime);
        
        assertEquals(createdTime, bid.getCreatedAt());
        assertEquals(updatedTime, bid.getUpdatedAt());
        assertTrue(bid.getUpdatedAt().after(bid.getCreatedAt()));
    }

    @Test
    @DisplayName("Should handle multiple bids for same car")
    void testMultipleBidsForSameCar() {
        // Create multiple bid objects for the same car
        Bid bid1 = new Bid();
        Bid bid2 = new Bid();
        
        User bidder1 = new User();
        bidder1.setId(1L);
        bidder1.setUsername("bidder1");
        
        User bidder2 = new User();
        bidder2.setId(2L);
        bidder2.setUsername("bidder2");
        
        bid1.setCar(car);
        bid1.setBidder(bidder1);
        bid1.setAmount(18000.00);
        
        bid2.setCar(car);
        bid2.setBidder(bidder2);
        bid2.setAmount(19000.00);
        
        // Both bids should reference the same car
        assertEquals(car, bid1.getCar());
        assertEquals(car, bid2.getCar());
        assertEquals(bid1.getCar().getId(), bid2.getCar().getId());
        
        // But have different bidders and amounts
        assertNotEquals(bid1.getBidder().getId(), bid2.getBidder().getId());
        assertNotEquals(bid1.getAmount(), bid2.getAmount());
        assertTrue(bid2.getAmount() > bid1.getAmount());
    }
}