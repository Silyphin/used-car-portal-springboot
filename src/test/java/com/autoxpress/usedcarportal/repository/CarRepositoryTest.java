package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class CarRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CarRepository carRepository;

    private User testUser;

    @BeforeEach
    public void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        testUser.setRole("ROLE_USER");
        testUser.setPhone("123456789");
        testUser.setCreatedAt(Timestamp.from(Instant.now()));
        testUser.setUpdatedAt(Timestamp.from(Instant.now()));
        testUser = entityManager.persistAndFlush(testUser);
    }

    @Test
    public void testFindByActiveTrue() {
        // Given
        Car activeCar = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car inactiveCar = createCar("Honda", "Civic", 2019, 20000.0, false);
        entityManager.persistAndFlush(activeCar);
        entityManager.persistAndFlush(inactiveCar);

        // When
        List<Car> activeCars = carRepository.findByActiveTrue();

        // Then
        assertThat(activeCars).hasSize(1);
        assertThat(activeCars.get(0).getMake()).isEqualTo("Toyota");
        assertThat(activeCars.get(0).isActive()).isTrue();
    }

    @Test
    public void testFindByMakeContainingIgnoreCase() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);

        // When
        List<Car> toyotaCars = carRepository.findByMakeContainingIgnoreCase("toy");

        // Then
        assertThat(toyotaCars).hasSize(1);
        assertThat(toyotaCars.get(0).getMake()).isEqualTo("Toyota");
    }

    @Test
    public void testFindByModelContainingIgnoreCase() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);

        // When
        List<Car> camryCars = carRepository.findByModelContainingIgnoreCase("cam");

        // Then
        assertThat(camryCars).hasSize(1);
        assertThat(camryCars.get(0).getModel()).isEqualTo("Camry");
    }

    @Test
    public void testFindByRegistrationYear() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);

        // When
        List<Car> cars2020 = carRepository.findByRegistrationYear(2020);

        // Then
        assertThat(cars2020).hasSize(1);
        assertThat(cars2020.get(0).getRegistrationYear()).isEqualTo(2020);
    }

    @Test
    public void testFindByPriceBetween() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        Car car3 = createCar("BMW", "X5", 2021, 50000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);
        entityManager.persistAndFlush(car3);

        // When
        List<Car> carsInRange = carRepository.findByPriceBetween(19000.0, 30000.0);

        // Then
        assertThat(carsInRange).hasSize(2);
    }

    @Test
    public void testFindByUserId() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);

        // When
        List<Car> userCars = carRepository.findByUserId(testUser.getId());

        // Then
        assertThat(userCars).hasSize(2);
    }

    @Test
    public void testFindActiveCarsWithSeller() {
        // Given
        Car activeCar = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car inactiveCar = createCar("Honda", "Civic", 2019, 20000.0, false);
        entityManager.persistAndFlush(activeCar);
        entityManager.persistAndFlush(inactiveCar);

        // When
        List<Car> activeCarsWithSeller = carRepository.findActiveCarsWithSeller();

        // Then
        assertThat(activeCarsWithSeller).hasSize(1);
        assertThat(activeCarsWithSeller.get(0).getUser()).isNotNull();
        assertThat(activeCarsWithSeller.get(0).isActive()).isTrue();
    }

    @Test
    public void testSearchActiveCarsWithSeller() {
        // Given
        Car car1 = createCar("Toyota", "Camry", 2020, 25000.0, true);
        Car car2 = createCar("Honda", "Civic", 2019, 20000.0, true);
        entityManager.persistAndFlush(car1);
        entityManager.persistAndFlush(car2);

        // When
        List<Car> searchResults = carRepository.searchActiveCarsWithSeller("Toyota", null, null, null, null);

        // Then
        assertThat(searchResults).hasSize(1);
        assertThat(searchResults.get(0).getMake()).isEqualTo("Toyota");
        assertThat(searchResults.get(0).getUser()).isNotNull();
    }

    private Car createCar(String make, String model, int year, double price, boolean active) {
        Car car = new Car();
        car.setMake(make);
        car.setModel(model);
        car.setRegistrationYear(year);
        car.setPrice(price);
        car.setActive(active);
        car.setUser(testUser);
        car.setCreatedAt(Timestamp.from(Instant.now()));
        car.setUpdatedAt(Timestamp.from(Instant.now()));
        return car;
    }
}