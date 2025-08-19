package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.*;
import com.autoxpress.usedcarportal.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.Timestamp;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CarService carService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private BidService bidService;

    @GetMapping("/profile")
    public String showProfile(Model model, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        model.addAttribute("user", user);
        model.addAttribute("cars", carService.getCarsByUserId(user.getId()));
        
        // Add appointments for cars owned by this user (seller perspective)
        // Using findAll() and filtering manually since getAppointmentsByCarOwner doesn't exist
        model.addAttribute("appointments", appointmentService.findAll().stream()
            .filter(appointment -> appointment.getCar().getUser().getId().equals(user.getId()))
            .collect(java.util.stream.Collectors.toList()));
        
        // Add bids placed on cars owned by this user (seller perspective)  
        model.addAttribute("bids", bidService.getBidsByCarOwner(user.getId()));
        
        // Add appointments made by this user (buyer perspective)
        // Using findAll() and filtering manually since getAppointmentsByUser doesn't exist
        model.addAttribute("myAppointments", appointmentService.findAll().stream()
            .filter(appointment -> appointment.getUser().getId().equals(user.getId()))
            .collect(java.util.stream.Collectors.toList()));
        
        // Add bids made by this user (buyer perspective)
        model.addAttribute("myBids", bidService.getBidsBybidder(user.getId()));
        
        return "user-profile";
    }

    // Update profile
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User user, 
                              Authentication authentication, 
                              RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.findByUsername(authentication.getName());
            currentUser.setEmail(user.getEmail());
            currentUser.setPhone(user.getPhone());
            userService.updateUser(currentUser);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Profile updated successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to update profile. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    // Delete car
    @PostMapping("/car/{id}/delete")
    public String deleteCar(@PathVariable Long id, 
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            Car car = carService.getCarById(id);
            
            // Check if car exists
            if (car == null) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Car not found.");
                return "redirect:/user/profile";
            }
            
            // Check if the car belongs to the current user
            if (!car.getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "You can only delete your own cars.");
                return "redirect:/user/profile";
            }
            
            // Delete the car
            carService.deleteCar(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Car deleted successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to delete car. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    // Book appointment - Fixed URL mapping
    @PostMapping("/appointment/book/{carId}")
    public String bookAppointment(@PathVariable Long carId, 
                                @RequestParam LocalDate date, 
                                @RequestParam LocalTime time, 
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            Car car = carService.getCarById(carId);
            if (car == null || !car.isActive()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Car not found or inactive.");
                return "redirect:/user/profile";
            }
            
            Appointment appointment = new Appointment();
            appointment.setCar(car);
            appointment.setUser(user);
            appointment.setAppointmentDate(date);
            appointment.setAppointmentTime(time);
            appointment.setStatus("PENDING");
            appointment.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            appointmentService.bookAppointment(appointment);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Appointment booked successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to book appointment. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    // Place bid - Fixed URL mapping
    @PostMapping("/bid/place/{carId}")
    public String placeBid(@PathVariable Long carId, 
                          @RequestParam double amount, 
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            Car car = carService.getCarById(carId);
            if (car == null || !car.isActive()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Car not found or inactive.");
                return "redirect:/user/profile";
            }
            
            // Check if user is trying to bid on their own car
            if (car.getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "You cannot bid on your own car.");
                return "redirect:/user/profile";
            }
            
            Bid bid = new Bid();
            bid.setCar(car);
            bid.setBidder(user);
            bid.setAmount(amount);
            bid.setStatus("PENDING");
            bid.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            bidService.placeBid(bid);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Bid placed successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to place bid. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    @PostMapping("/appointment/{id}/confirm")
    public String confirmAppointment(@PathVariable Long id, 
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            // Since confirmAppointment doesn't exist, use approveAppointment
            appointmentService.approveAppointment(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Appointment confirmed successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to confirm appointment. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    @PostMapping("/appointment/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id, 
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            // Since cancelAppointment doesn't exist, use denyAppointment
            appointmentService.denyAppointment(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Appointment cancelled successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to cancel appointment. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    @PostMapping("/bid/{id}/accept")
    public String acceptBid(@PathVariable Long id, 
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            bidService.acceptBid(id, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", 
                "Bid accepted successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to accept bid. Please try again.");
        }
        
        return "redirect:/user/profile";
    }

    @PostMapping("/bid/{id}/reject")
    public String rejectBid(@PathVariable Long id, 
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(authentication.getName());
            bidService.rejectBid(id, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", 
                "Bid rejected successfully!");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to reject bid. Please try again.");
        }
        
        return "redirect:/user/profile";
    }
}