package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Appointment;
import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class AppointmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private User carOwner;
    private User appointmentUser;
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

        // Create appointment user
        appointmentUser = new User();
        appointmentUser.setUsername("appointmentuser");
        appointmentUser.setPassword("password");
        appointmentUser.setEmail("appointment@example.com");
        appointmentUser.setRole("ROLE_USER");
        appointmentUser.setPhone("987654321");
        appointmentUser.setCreatedAt(Timestamp.from(Instant.now()));
        appointmentUser.setUpdatedAt(Timestamp.from(Instant.now()));
        appointmentUser = entityManager.persistAndFlush(appointmentUser);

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
    public void testFindByCarIdAndAppointmentDateAndAppointmentTime() {
        // Given
        LocalDate appointmentDate = LocalDate.of(2025, 6, 15);
        LocalTime appointmentTime = LocalTime.of(14, 30);
        
        Appointment appointment = createAppointment(testCar, appointmentUser, appointmentDate, appointmentTime, "APPROVED");
        entityManager.persistAndFlush(appointment);

        // When
        List<Appointment> appointments = appointmentRepository.findByCarIdAndAppointmentDateAndAppointmentTime(
            testCar.getId(), appointmentDate, appointmentTime);

        // Then
        assertThat(appointments).hasSize(1);
        assertThat(appointments.get(0).getAppointmentDate()).isEqualTo(appointmentDate);
        assertThat(appointments.get(0).getAppointmentTime()).isEqualTo(appointmentTime);
    }

    @Test
    public void testGetAppointmentsByCarOwner() {
        // Given
        LocalDate appointmentDate = LocalDate.of(2025, 6, 15);
        LocalTime appointmentTime = LocalTime.of(14, 30);
        
        Appointment appointment1 = createAppointment(testCar, appointmentUser, appointmentDate, appointmentTime, "APPROVED");
        Appointment appointment2 = createAppointment(testCar, appointmentUser, appointmentDate.plusDays(1), appointmentTime, "PENDING");
        entityManager.persistAndFlush(appointment1);
        entityManager.persistAndFlush(appointment2);

        // When
        List<Appointment> appointments = appointmentRepository.getAppointmentsByCarOwner(carOwner.getId());

        // Then
        assertThat(appointments).hasSize(2);
        assertThat(appointments).allMatch(appointment -> 
            appointment.getCar().getUser().getId().equals(carOwner.getId()));
    }

    @Test
    public void testFindByUserId() {
        // Given
        LocalDate appointmentDate = LocalDate.of(2025, 6, 15);
        LocalTime appointmentTime = LocalTime.of(14, 30);
        
        Appointment appointment1 = createAppointment(testCar, appointmentUser, appointmentDate, appointmentTime, "APPROVED");
        Appointment appointment2 = createAppointment(testCar, appointmentUser, appointmentDate.plusDays(1), appointmentTime, "PENDING");
        entityManager.persistAndFlush(appointment1);
        entityManager.persistAndFlush(appointment2);

        // When
        List<Appointment> appointments = appointmentRepository.findByUserId(appointmentUser.getId());

        // Then
        assertThat(appointments).hasSize(2);
        assertThat(appointments).allMatch(appointment -> 
            appointment.getUser().getId().equals(appointmentUser.getId()));
    }

    @Test
    public void testFindByCarIdAndAppointmentDateAndAppointmentTimeEmpty() {
        // Given
        LocalDate appointmentDate = LocalDate.of(2025, 6, 15);
        LocalTime appointmentTime = LocalTime.of(14, 30);

        // When
        List<Appointment> appointments = appointmentRepository.findByCarIdAndAppointmentDateAndAppointmentTime(
            999L, appointmentDate, appointmentTime);

        // Then
        assertThat(appointments).isEmpty();
    }

    @Test
    public void testGetAppointmentsByCarOwnerEmpty() {
        // When
        List<Appointment> appointments = appointmentRepository.getAppointmentsByCarOwner(999L);

        // Then
        assertThat(appointments).isEmpty();
    }

    @Test
    public void testFindByUserIdEmpty() {
        // When
        List<Appointment> appointments = appointmentRepository.findByUserId(999L);

        // Then
        assertThat(appointments).isEmpty();
    }

    private Appointment createAppointment(Car car, User user, LocalDate date, LocalTime time, String status) {
        Appointment appointment = new Appointment();
        appointment.setCar(car);
        appointment.setUser(user);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setStatus(status);
        appointment.setCreatedAt(Timestamp.from(Instant.now()));
        appointment.setUpdatedAt(Timestamp.from(Instant.now()));
        return appointment;
    }
}