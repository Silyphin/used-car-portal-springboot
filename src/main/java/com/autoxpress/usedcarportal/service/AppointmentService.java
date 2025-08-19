package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.Appointment;
import com.autoxpress.usedcarportal.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    public Appointment bookAppointment(Appointment appointment) {
        appointment.setStatus("PENDING");
        appointment.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return appointmentRepository.save(appointment);
    }

    public Appointment approveAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
        appointment.setStatus("APPROVED");
        appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return appointmentRepository.save(appointment);
    }

    public Appointment denyAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
        appointment.setStatus("DENIED");
        appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return appointmentRepository.save(appointment);
    }

    public Appointment confirmAppointment(Long appointmentId, Long userId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
        
        // Verify the user owns the car or is the appointment maker
        if (!appointment.getCar().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized to confirm this appointment");
        }
        
        appointment.setStatus("CONFIRMED");
        appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return appointmentRepository.save(appointment);
    }

    public Appointment cancelAppointment(Long appointmentId, Long userId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
        
        // Verify the user owns the car or is the appointment maker
        if (!appointment.getCar().getUser().getId().equals(userId) && 
            !appointment.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized to cancel this appointment");
        }
        
        appointment.setStatus("CANCELLED");
        appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> getAppointmentsByCarOwner(Long userId) {
        return appointmentRepository.getAppointmentsByCarOwner(userId);
    }

    public List<Appointment> getAppointmentsByUser(Long userId) {
        return appointmentRepository.findAll().stream()
            .filter(appointment -> appointment.getUser().getId().equals(userId))
            .collect(java.util.stream.Collectors.toList());
    }
}