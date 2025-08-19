package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Bid;
import com.autoxpress.usedcarportal.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class BidService {

    @Autowired
    private BidRepository bidRepository;

    public Bid placeBid(Bid bid) {
        if (bid.getBidder().getId().equals(bid.getCar().getUser().getId())) {
            throw new IllegalArgumentException("Cannot bid on your own car");
        }
        bid.setStatus("PENDING");
        bid.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return bidRepository.save(bid);
    }

    public Bid approveBid(Long bidId) {
        Bid bid = bidRepository.findById(bidId).orElseThrow();
        bid.setStatus("APPROVED");
        bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return bidRepository.save(bid);
    }

    public List<Bid> getBidsByCarId(Long carId) {
        return bidRepository.findByCarId(carId);
    }
    
    public List<Bid> getBidsByCarOwner(Long userId) {
        return bidRepository.findByCarUserId(userId);
    }

    public List<Bid> getBidsBybidder(Long bidderId) {
        return bidRepository.findByBidderId(bidderId);
    }

    public Bid acceptBid(Long bidId, Long carOwnerId) {
        Bid bid = bidRepository.findById(bidId).orElseThrow();
        
        if (!bid.getCar().getUser().getId().equals(carOwnerId)) {
            throw new IllegalArgumentException("Unauthorized to accept this bid");
        }
        
        bid.setStatus("ACCEPTED");
        bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return bidRepository.save(bid);
    }

    public Bid rejectBid(Long bidId, Long carOwnerId) {
        Bid bid = bidRepository.findById(bidId).orElseThrow();
        
        // Verify the current user owns the car
        if (!bid.getCar().getUser().getId().equals(carOwnerId)) {
            throw new IllegalArgumentException("Unauthorized to reject this bid");
        }
        
        bid.setStatus("REJECTED");
        bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return bidRepository.save(bid);
    }
}