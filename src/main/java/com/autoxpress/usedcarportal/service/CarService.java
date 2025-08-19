package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarService {
    @Autowired
    private CarRepository carRepository;

    // Gets active cars with seller info - prevents null user issues
    public List<Car> getActiveCars() {
        return carRepository.findActiveCarsWithSeller();
    }

    public Car saveCar(Car car) {
        return carRepository.save(car);
    }
    
    public void deleteCar(Long id) {
        // Check if car exists first
        if (!carRepository.existsById(id)) {
            throw new IllegalArgumentException("Car not found with id: " + id);
        }
        // Use deleteById to avoid ambiguity
        carRepository.deleteById(id);
    }

    public Car deactivateCar(Long carId) {
        Car car = carRepository.findById(carId)
            .orElseThrow(() -> new IllegalArgumentException("Car not found with id: " + carId));
        car.setActive(false);
        return carRepository.save(car);
    }

    public Car activateCar(Long carId) {
        Car car = carRepository.findById(carId).orElseThrow();
        car.setActive(true);
        return carRepository.save(car);
    }

    // Updated to use the new repository method with user data
    public List<Car> searchCars(String make, String carModel, Integer year, Double minPrice, Double maxPrice) {
        return carRepository.searchActiveCarsWithSeller(make, carModel, year, minPrice, maxPrice);
    }

    public List<Car> getCarsByUserId(Long userId) {
        return carRepository.findByUserId(userId);
    }

    // Additional helper methods
    public Car getCarById(Long id) {
        return carRepository.findById(id).orElse(null);
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
}