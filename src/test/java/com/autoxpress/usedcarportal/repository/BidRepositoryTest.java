package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Bid;
import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class BidRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BidRepository bidRepository;

    private User carOwner;
    private User bidder;
    private Car testCar;

    @BeforeEach
    public void setUp() {
        // Create car owner
        carOwner = new User();
        carOwner.setUsername("carowner");
        carOwner.setPassword("password");
        carOwner.setEmail("owner@example.com");
        carOwner.setRole("ROLE_USER");
        carOwner.setPhone("123456789");
        carOwner.setCreatedAt(Timestamp.from(Instant.now()));
        carOwner.setUpdatedAt(Timestamp.from(Instant.now()));
        carOwner = entityManager.persistAndFlush(carOwner);

        // Create bidder
        bidder = new User();
        bidder.setUsername("bidder");
        bidder.setPassword("password");
        bidder.setEmail("bidder@example.com");
        bidder.setRole("ROLE_USER");
        bidder.setPhone("987654321");
        bidder.setCreatedAt(Timestamp.from(Instant.now()));
        bidder.setUpdatedAt(Timestamp.from(Instant.now()));
        bidder = entityManager.persistAndFlush(bidder);

        // Create car
        testCar = new Car();
        testCar.setMake("Toyota");
        testCar.setModel("Camry");
        testCar.setRegistrationYear(2020);
        testCar.setPrice(25000.0);
        testCar.setActive(true);
        testCar.setUser(carOwner);
        testCar.setCreatedAt(Timestamp.from(Instant.now()));
        testCar.setUpdatedAt(Timestamp.from(Instant.now()));
        testCar = entityManager.persistAndFlush(testCar);
    }

    @Test
    public void testFindByCarId() {
        // Given
        Bid bid1 = createBid(testCar, bidder, 24000.0, "PENDING");
        Bid bid2 = createBid(testCar, bidder, 25000.0, "ACCEPTED");
        entityManager.persistAndFlush(bid1);
        entityManager.persistAndFlush(bid2);

        // When
        List<Bid> bids = bidRepository.findByCarId(testCar.getId());

        // Then
        assertThat(bids).hasSize(2);
        assertThat(bids).extracting(Bid::getAmount).containsExactlyInAnyOrder(24000.0, 25000.0);
    }

    @Test
    public void testFindByCarUserId() {
        // Given
        Bid bid1 = createBid(testCar, bidder, 24000.0, "PENDING");
        Bid bid2 = createBid(testCar, bidder, 25000.0, "ACCEPTED");
        entityManager.persistAndFlush(bid1);
        entityManager.persistAndFlush(bid2);

        // When
        List<Bid> bids = bidRepository.findByCarUserId(carOwner.getId());

        // Then
        assertThat(bids).hasSize(2);
        assertThat(bids).allMatch(bid -> bid.getCar().getUser().getId().equals(carOwner.getId()));
    }

    @Test
    public void testFindByBidderId() {
        // Given
        Bid bid1 = createBid(testCar, bidder, 24000.0, "PENDING");
        Bid bid2 = createBid(testCar, bidder, 25000.0, "ACCEPTED");
        entityManager.persistAndFlush(bid1);
        entityManager.persistAndFlush(bid2);

        // When
        List<Bid> bids = bidRepository.findByBidderId(bidder.getId());

        // Then
        assertThat(bids).hasSize(2);
        assertThat(bids).allMatch(bid -> bid.getBidder().getId().equals(bidder.getId()));
    }

    @Test
    public void testFindByCarIdEmpty() {
        // When
        List<Bid> bids = bidRepository.findByCarId(999L);

        // Then
        assertThat(bids).isEmpty();
    }

    @Test
    public void testFindByBidderIdEmpty() {
        // When
        List<Bid> bids = bidRepository.findByBidderId(999L);

        // Then
        assertThat(bids).isEmpty();
    }

    private Bid createBid(Car car, User bidder, double amount, String status) {
        Bid bid = new Bid();
        bid.setCar(car);
        bid.setBidder(bidder);
        bid.setAmount(amount);
        bid.setStatus(status);
        bid.setCreatedAt(Timestamp.from(Instant.now()));
        bid.setUpdatedAt(Timestamp.from(Instant.now()));
        return bid;
    }
}