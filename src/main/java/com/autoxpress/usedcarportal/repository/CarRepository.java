package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {
    // Fixed: Should be findByActiveTrue() since the field is 'active'
    List<Car> findByActiveTrue();
    List<Car> findByMakeContainingIgnoreCase(String make);
    List<Car> findByModelContainingIgnoreCase(String model);
    List<Car> findByRegistrationYear(int year);
    List<Car> findByPriceBetween(double minPrice, double maxPrice);
    List<Car> findByUserId(Long userId);

    // This query is correct - uses JOIN FETCH to ensure user data is loaded
    @Query("SELECT c FROM Car c JOIN FETCH c.user WHERE c.active = true")
    List<Car> findActiveCarsWithSeller();
    
    // Add search method that includes user data
    @Query("SELECT c FROM Car c JOIN FETCH c.user WHERE c.active = true " +
           "AND (:make IS NULL OR :make = '' OR LOWER(c.make) LIKE LOWER(CONCAT('%', :make, '%'))) " +
           "AND (:model IS NULL OR :model = '' OR LOWER(c.model) LIKE LOWER(CONCAT('%', :model, '%'))) " +
           "AND (:year IS NULL OR c.registrationYear = :year) " +
           "AND (:minPrice IS NULL OR c.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR c.price <= :maxPrice)")
    List<Car> searchActiveCarsWithSeller(@Param("make") String make, 
                                        @Param("model") String model, 
                                        @Param("year") Integer year, 
                                        @Param("minPrice") Double minPrice, 
                                        @Param("maxPrice") Double maxPrice);
}