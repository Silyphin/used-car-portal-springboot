package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCarIdAndAppointmentDateAndAppointmentTime(Long carId, LocalDate date, LocalTime time);
    
    @Query("SELECT a FROM Appointment a WHERE a.car.user.id = :userId")
    List<Appointment> getAppointmentsByCarOwner(@Param("userId") Long userId);
    
    @Query("SELECT a FROM Appointment a WHERE a.user.id = :userId")
    List<Appointment> findByUserId(@Param("userId") Long userId);
}