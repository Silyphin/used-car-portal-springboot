package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Appointment;
import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment testAppointment;
    private User carOwner;
    private User appointmentUser;
    private Car testCar;

    @BeforeEach
    void setUp() {
        carOwner = new User();
        carOwner.setId(1L);
        carOwner.setUsername("carowner");

        appointmentUser = new User();
        appointmentUser.setId(2L);
        appointmentUser.setUsername("buyer");

        testCar = new Car();
        testCar.setId(1L);
        testCar.setMake("Toyota");
        testCar.setModel("Camry");
        testCar.setUser(carOwner);

        testAppointment = new Appointment();
        testAppointment.setId(1L);
        testAppointment.setAppointmentDate(LocalDate.now().plusDays(1));
        testAppointment.setAppointmentTime(LocalTime.of(10, 0));
        testAppointment.setStatus("PENDING");
        testAppointment.setCar(testCar);
        testAppointment.setUser(appointmentUser);
    }

    @Test
    void bookAppointment_ShouldSetStatusAndTimestamps() {
        Appointment newAppointment = new Appointment();
        newAppointment.setAppointmentDate(LocalDate.now().plusDays(1));
        newAppointment.setAppointmentTime(LocalTime.of(14, 0));
        newAppointment.setCar(testCar);
        newAppointment.setUser(appointmentUser);

        when(appointmentRepository.save(any(Appointment.class))).thenReturn(newAppointment);

        Appointment result = appointmentService.bookAppointment(newAppointment);

        assertEquals("PENDING", newAppointment.getStatus());
        assertNotNull(newAppointment.getCreatedAt());
        assertNotNull(newAppointment.getUpdatedAt());
        verify(appointmentRepository).save(newAppointment);
    }

    @Test
    void approveAppointment_WithValidId_ShouldUpdateStatus() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(testAppointment)).thenReturn(testAppointment);

        Appointment result = appointmentService.approveAppointment(1L);

        assertEquals("APPROVED", testAppointment.getStatus());
        assertNotNull(testAppointment.getUpdatedAt());
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository).save(testAppointment);
    }

    @Test
    void approveAppointment_WithInvalidId_ShouldThrowException() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> appointmentService.approveAppointment(1L));
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void denyAppointment_WithValidId_ShouldUpdateStatus() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(testAppointment)).thenReturn(testAppointment);

        Appointment result = appointmentService.denyAppointment(1L);

        assertEquals("DENIED", testAppointment.getStatus());
        assertNotNull(testAppointment.getUpdatedAt());
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository).save(testAppointment);
    }

    @Test
    void confirmAppointment_WithCarOwner_ShouldConfirm() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(testAppointment)).thenReturn(testAppointment);

        Appointment result = appointmentService.confirmAppointment(1L, 1L);

        assertEquals("CONFIRMED", testAppointment.getStatus());
        assertNotNull(testAppointment.getUpdatedAt());
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository).save(testAppointment);
    }

    @Test
    void confirmAppointment_WithUnauthorizedUser_ShouldThrowException() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.confirmAppointment(1L, 99L));

        assertEquals("Unauthorized to confirm this appointment", exception.getMessage());
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void cancelAppointment_WithCarOwner_ShouldCancel() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(testAppointment)).thenReturn(testAppointment);

        Appointment result = appointmentService.cancelAppointment(1L, 1L);

        assertEquals("CANCELLED", testAppointment.getStatus());
        assertNotNull(testAppointment.getUpdatedAt());
        verify(appointmentRepository).findById(1L);
        verify(appointmentRepository).save(testAppointment);
    }

    @Test
    void cancelAppointment_WithAppointmentUser_ShouldCancel() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(testAppointment)).thenReturn(testAppointment);

        Appointment result = appointmentService.cancelAppointment(1L, 2L);

        assertEquals("CANCELLED", testAppointment.getStatus());
        verify(appointmentRepository).save(testAppointment);
    }

    @Test
    void cancelAppointment_WithUnauthorizedUser_ShouldThrowException() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(testAppointment));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(1L, 99L));

        assertEquals("Unauthorized to cancel this appointment", exception.getMessage());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void findAll_ShouldReturnAllAppointments() {
        List<Appointment> expectedAppointments = Arrays.asList(testAppointment);
        when(appointmentRepository.findAll()).thenReturn(expectedAppointments);

        List<Appointment> result = appointmentService.findAll();

        assertEquals(expectedAppointments, result);
        verify(appointmentRepository).findAll();
    }

    @Test
    void getAppointmentsByCarOwner_ShouldReturnOwnerAppointments() {
        List<Appointment> expectedAppointments = Arrays.asList(testAppointment);
        when(appointmentRepository.getAppointmentsByCarOwner(1L)).thenReturn(expectedAppointments);

        List<Appointment> result = appointmentService.getAppointmentsByCarOwner(1L);

        assertEquals(expectedAppointments, result);
        verify(appointmentRepository).getAppointmentsByCarOwner(1L);
    }

    @Test
    void getAppointmentsByUser_ShouldReturnUserAppointments() {
        List<Appointment> allAppointments = Arrays.asList(testAppointment);
        when(appointmentRepository.findAll()).thenReturn(allAppointments);

        List<Appointment> result = appointmentService.getAppointmentsByUser(2L);

        assertEquals(1, result.size());
        assertEquals(testAppointment, result.get(0));
        verify(appointmentRepository).findAll();
    }
}