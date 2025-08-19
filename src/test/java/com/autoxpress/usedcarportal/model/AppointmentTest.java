package com.autoxpress.usedcarportal.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@DisplayName("Appointment Model Tests")
class AppointmentTest {

    private Appointment appointment;
    private User user;
    private Car car;
    private Timestamp testTimestamp;

    @BeforeEach
    void setUp() {
        appointment = new Appointment();
        user = new User();
        car = new Car();
        testTimestamp = Timestamp.from(Instant.now());
        
        // Set up test user
        user.setId(1L);
        user.setUsername("testuser");
        
        // Set up test car
        car.setId(1L);
        car.setMake("Toyota");
        car.setModel("Corolla");
    }

    @Test
    @DisplayName("Should create appointment with valid data")
    void testAppointmentCreation() {
        // Arrange
        LocalDate appointmentDate = LocalDate.of(2025, 6, 15);
        LocalTime appointmentTime = LocalTime.of(14, 30);

        // Act
        appointment.setId(1L);
        appointment.setAppointmentDate(appointmentDate);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus("PENDING");
        appointment.setUser(user);
        appointment.setCar(car);
        appointment.setCreatedAt(testTimestamp);
        appointment.setUpdatedAt(testTimestamp);

        // Assert
        assertEquals(1L, appointment.getId());
        assertEquals(appointmentDate, appointment.getAppointmentDate());
        assertEquals(appointmentTime, appointment.getAppointmentTime());
        assertEquals("PENDING", appointment.getStatus());
        assertEquals(user, appointment.getUser());
        assertEquals(car, appointment.getCar());
        assertEquals(testTimestamp, appointment.getCreatedAt());
        assertEquals(testTimestamp, appointment.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle different appointment statuses")
    void testAppointmentStatusChanges() {
        String[] statuses = {"PENDING", "APPROVED", "DENIED", "COMPLETED", "CANCELLED"};
        
        for (String status : statuses) {
            appointment.setStatus(status);
            assertEquals(status, appointment.getStatus());
        }
    }

    @Test
    @DisplayName("Should validate appointment date and time")
    void testAppointmentDateTime() {
        LocalDate futureDate = LocalDate.now().plusDays(7);
        LocalTime morningTime = LocalTime.of(9, 0);
        LocalTime afternoonTime = LocalTime.of(15, 30);
        LocalTime eveningTime = LocalTime.of(18, 0);

        appointment.setAppointmentDate(futureDate);
        appointment.setAppointmentTime(morningTime);
        assertEquals(futureDate, appointment.getAppointmentDate());
        assertEquals(morningTime, appointment.getAppointmentTime());

        appointment.setAppointmentTime(afternoonTime);
        assertEquals(afternoonTime, appointment.getAppointmentTime());

        appointment.setAppointmentTime(eveningTime);
        assertEquals(eveningTime, appointment.getAppointmentTime());
    }

    @Test
    @DisplayName("Should maintain relationships with user and car")
    void testAppointmentRelationships() {
        appointment.setUser(user);
        appointment.setCar(car);

        assertEquals(user, appointment.getUser());
        assertEquals(car, appointment.getCar());
        assertEquals(1L, appointment.getUser().getId());
        assertEquals(1L, appointment.getCar().getId());
        assertEquals("testuser", appointment.getUser().getUsername());
        assertEquals("Toyota Corolla", appointment.getCar().getMake() + " " + appointment.getCar().getModel());
    }

    @Test
    @DisplayName("Should handle past and future dates")
    void testAppointmentDateRange() {
        LocalDate pastDate = LocalDate.now().minusDays(5);
        LocalDate futureDate = LocalDate.now().plusDays(10);
        LocalDate todayDate = LocalDate.now();

        appointment.setAppointmentDate(pastDate);
        assertEquals(pastDate, appointment.getAppointmentDate());

        appointment.setAppointmentDate(futureDate);
        assertEquals(futureDate, appointment.getAppointmentDate());

        appointment.setAppointmentDate(todayDate);
        assertEquals(todayDate, appointment.getAppointmentDate());
    }

    @Test
    @DisplayName("Should handle time precision")
    void testAppointmentTimePrecision() {
        LocalTime timeWithSeconds = LocalTime.of(14, 30, 45);
        LocalTime timeWithoutSeconds = LocalTime.of(14, 30);

        appointment.setAppointmentTime(timeWithSeconds);
        assertEquals(timeWithSeconds, appointment.getAppointmentTime());

        appointment.setAppointmentTime(timeWithoutSeconds);
        assertEquals(timeWithoutSeconds, appointment.getAppointmentTime());
    }
}