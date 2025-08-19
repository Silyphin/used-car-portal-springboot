package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Bid;
import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.repository.BidRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidServiceTest {

    @Mock
    private BidRepository bidRepository;

    @InjectMocks
    private BidService bidService;

    private Bid testBid;
    private User carOwner;
    private User bidder;
    private Car testCar;

    @BeforeEach
    void setUp() {
        carOwner = new User();
        carOwner.setId(1L);
        carOwner.setUsername("carowner");

        bidder = new User();
        bidder.setId(2L);
        bidder.setUsername("bidder");

        testCar = new Car();
        testCar.setId(1L);
        testCar.setMake("Toyota");
        testCar.setModel("Camry");
        testCar.setUser(carOwner);

        testBid = new Bid();
        testBid.setId(1L);
        testBid.setAmount(25000.0);
        testBid.setStatus("PENDING");
        testBid.setCar(testCar);
        testBid.setBidder(bidder);
    }

    @Test
    void placeBid_WithValidBid_ShouldSetStatusAndTimestamps() {
        Bid newBid = new Bid();
        newBid.setAmount(30000.0);
        newBid.setCar(testCar);
        newBid.setBidder(bidder);

        when(bidRepository.save(any(Bid.class))).thenReturn(newBid);

        Bid result = bidService.placeBid(newBid);

        assertEquals("PENDING", newBid.getStatus());
        assertNotNull(newBid.getCreatedAt());
        assertNotNull(newBid.getUpdatedAt());
        verify(bidRepository).save(newBid);
    }

    @Test
    void placeBid_WhenBiddingOnOwnCar_ShouldThrowException() {
        Bid invalidBid = new Bid();
        invalidBid.setAmount(30000.0);
        invalidBid.setCar(testCar);
        invalidBid.setBidder(carOwner); 

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid(invalidBid));

        assertEquals("Cannot bid on your own car", exception.getMessage());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void approveBid_WithValidId_ShouldUpdateStatus() {
        when(bidRepository.findById(1L)).thenReturn(Optional.of(testBid));
        when(bidRepository.save(testBid)).thenReturn(testBid);

        Bid result = bidService.approveBid(1L);

        assertEquals("APPROVED", testBid.getStatus());
        assertNotNull(testBid.getUpdatedAt());
        verify(bidRepository).findById(1L);
        verify(bidRepository).save(testBid);
    }

    @Test
    void approveBid_WithInvalidId_ShouldThrowException() {
        when(bidRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> bidService.approveBid(1L));
        verify(bidRepository).findById(1L);
        verify(bidRepository, never()).save(any());
    }

    @Test
    void getBidsByCarId_ShouldReturnCarBids() {
        List<Bid> expectedBids = Arrays.asList(testBid);
        when(bidRepository.findByCarId(1L)).thenReturn(expectedBids);

        List<Bid> result = bidService.getBidsByCarId(1L);

        assertEquals(expectedBids, result);
        verify(bidRepository).findByCarId(1L);
    }

    @Test
    void getBidsByCarOwner_ShouldReturnOwnerBids() {
        List<Bid> expectedBids = Arrays.asList(testBid);
        when(bidRepository.findByCarUserId(1L)).thenReturn(expectedBids);

        List<Bid> result = bidService.getBidsByCarOwner(1L);

        assertEquals(expectedBids, result);
        verify(bidRepository).findByCarUserId(1L);
    }

    @Test
    void getBidsBybidder_ShouldReturnBidderBids() {
        List<Bid> expectedBids = Arrays.asList(testBid);
        when(bidRepository.findByBidderId(2L)).thenReturn(expectedBids);

        List<Bid> result = bidService.getBidsBybidder(2L);

        assertEquals(expectedBids, result);
        verify(bidRepository).findByBidderId(2L);
    }

    @Test
    void acceptBid_WithCarOwner_ShouldAcceptBid() {
        when(bidRepository.findById(1L)).thenReturn(Optional.of(testBid));
        when(bidRepository.save(testBid)).thenReturn(testBid);

        Bid result = bidService.acceptBid(1L, 1L);

        assertEquals("ACCEPTED", testBid.getStatus());
        assertNotNull(testBid.getUpdatedAt());
        verify(bidRepository).findById(1L);
        verify(bidRepository).save(testBid);
    }

    @Test
    void acceptBid_WithUnauthorizedUser_ShouldThrowException() {
        when(bidRepository.findById(1L)).thenReturn(Optional.of(testBid));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bidService.acceptBid(1L, 99L));

        assertEquals("Unauthorized to accept this bid", exception.getMessage());
        verify(bidRepository).findById(1L);
        verify(bidRepository, never()).save(any());
    }

    @Test
    void rejectBid_WithCarOwner_ShouldRejectBid() {
        when(bidRepository.findById(1L)).thenReturn(Optional.of(testBid));
        when(bidRepository.save(testBid)).thenReturn(testBid);

        Bid result = bidService.rejectBid(1L, 1L);

        assertEquals("REJECTED", testBid.getStatus());
        assertNotNull(testBid.getUpdatedAt());
        verify(bidRepository).findById(1L);
        verify(bidRepository).save(testBid);
    }

    @Test
    void rejectBid_WithUnauthorizedUser_ShouldThrowException() {
        when(bidRepository.findById(1L)).thenReturn(Optional.of(testBid));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bidService.rejectBid(1L, 99L));

        assertEquals("Unauthorized to reject this bid", exception.getMessage());
        verify(bidRepository).findById(1L);
        verify(bidRepository, never()).save(any());
    }
}