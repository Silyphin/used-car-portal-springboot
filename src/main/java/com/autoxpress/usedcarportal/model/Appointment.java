package com.autoxpress.usedcarportal.model;

   import jakarta.persistence.*;
   import java.sql.Timestamp;
   import java.time.LocalDate;
   import java.time.LocalTime;

   @Entity
   @Table(name = "appointments")
   public class Appointment {
       @Id
       @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       @Column(name = "appointment_date", nullable = false)
       private LocalDate appointmentDate;

       @Column(name = "appointment_time", nullable = false)
       private LocalTime appointmentTime;

       @Column(nullable = false)
       private String status;

       @Column(name = "created_at", nullable = false)
       private Timestamp createdAt;

       @Column(name = "updated_at", nullable = false)
       private Timestamp updatedAt;

       @ManyToOne
       @JoinColumn(name = "car_id", nullable = false)
       private Car car;

       @ManyToOne
       @JoinColumn(name = "user_id", nullable = false)
       private User user;

       // Getters and Setters
       public Long getId() { return id; }
       public void setId(Long id) { this.id = id; }
       public LocalDate getAppointmentDate() { return appointmentDate; }
       public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
       public LocalTime getAppointmentTime() { return appointmentTime; }
       public void setAppointmentTime(LocalTime appointmentTime) { this.appointmentTime = appointmentTime; }
       public String getStatus() { return status; }
       public void setStatus(String status) { this.status = status; }
       public Timestamp getCreatedAt() { return createdAt; }
       public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
       public Timestamp getUpdatedAt() { return updatedAt; }
       public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
       public Car getCar() { return car; }
       public void setCar(Car car) { this.car = car; }
       public User getUser() { return user; }
       public void setUser(User user) { this.user = user; }
   }