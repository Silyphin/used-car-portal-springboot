package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.repository.CarRepository;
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
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    private Car testCar;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testCar = new Car();
        testCar.setId(1L);
        testCar.setMake("Toyota");
        testCar.setModel("Camry");
        testCar.setRegistrationYear(2020);
        testCar.setPrice(25000.0);
        testCar.setActive(true);
        testCar.setUser(testUser);
    }

    @Test
    void getActiveCars_ShouldReturnActiveCars() {
        List<Car> expectedCars = Arrays.asList(testCar);
        when(carRepository.findActiveCarsWithSeller()).thenReturn(expectedCars);

        List<Car> result = carService.getActiveCars();

        assertEquals(expectedCars, result);
        verify(carRepository).findActiveCarsWithSeller();
    }

    @Test
    void saveCar_ShouldReturnSavedCar() {
        when(carRepository.save(testCar)).thenReturn(testCar);

        Car result = carService.saveCar(testCar);

        assertEquals(testCar, result);
        verify(carRepository).save(testCar);
    }

    @Test
    void deleteCar_WithValidId_ShouldDeleteCar() {
        when(carRepository.existsById(1L)).thenReturn(true);

        carService.deleteCar(1L);

        verify(carRepository).existsById(1L);
        verify(carRepository).deleteById(1L);
    }

    @Test
    void deleteCar_WithInvalidId_ShouldThrowException() {
        when(carRepository.existsById(1L)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> carService.deleteCar(1L));

        assertEquals("Car not found with id: 1", exception.getMessage());
        verify(carRepository).existsById(1L);
        verify(carRepository, never()).deleteById(any());
    }

    @Test
    void deactivateCar_WithValidId_ShouldDeactivateCar() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(testCar));
        when(carRepository.save(testCar)).thenReturn(testCar);

        Car result = carService.deactivateCar(1L);

        assertFalse(result.isActive());
        verify(carRepository).findById(1L);
        verify(carRepository).save(testCar);
    }

    @Test
    void deactivateCar_WithInvalidId_ShouldThrowException() {
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> carService.deactivateCar(1L));

        assertEquals("Car not found with id: 1", exception.getMessage());
    }

    @Test
    void activateCar_WithValidId_ShouldActivateCar() {
        testCar.setActive(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(testCar));
        when(carRepository.save(testCar)).thenReturn(testCar);

        Car result = carService.activateCar(1L);

        assertTrue(result.isActive());
        verify(carRepository).findById(1L);
        verify(carRepository).save(testCar);
    }

    @Test
    void searchCars_ShouldReturnSearchResults() {
        List<Car> expectedCars = Arrays.asList(testCar);
        when(carRepository.searchActiveCarsWithSeller("Toyota", "Camry", 2020, 20000.0, 30000.0))
            .thenReturn(expectedCars);

        List<Car> result = carService.searchCars("Toyota", "Camry", 2020, 20000.0, 30000.0);

        assertEquals(expectedCars, result);
        verify(carRepository).searchActiveCarsWithSeller("Toyota", "Camry", 2020, 20000.0, 30000.0);
    }

    @Test
    void getCarsByUserId_ShouldReturnUserCars() {
        List<Car> expectedCars = Arrays.asList(testCar);
        when(carRepository.findByUserId(1L)).thenReturn(expectedCars);

        List<Car> result = carService.getCarsByUserId(1L);

        assertEquals(expectedCars, result);
        verify(carRepository).findByUserId(1L);
    }

    @Test
    void getCarById_WithValidId_ShouldReturnCar() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(testCar));

        Car result = carService.getCarById(1L);

        assertEquals(testCar, result);
        verify(carRepository).findById(1L);
    }

    @Test
    void getCarById_WithInvalidId_ShouldReturnNull() {
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        Car result = carService.getCarById(1L);

        assertNull(result);
        verify(carRepository).findById(1L);
    }

    @Test
    void getAllCars_ShouldReturnAllCars() {
        List<Car> expectedCars = Arrays.asList(testCar);
        when(carRepository.findAll()).thenReturn(expectedCars);

        List<Car> result = carService.getAllCars();

        assertEquals(expectedCars, result);
        verify(carRepository).findAll();
    }
}