package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByCarId(Long carId);
    List<Bid> findByCarUserId(Long userId);
    List<Bid> findByBidderId(Long bidderId);
}