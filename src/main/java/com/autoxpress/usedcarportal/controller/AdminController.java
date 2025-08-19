package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.service.UserService;
import com.autoxpress.usedcarportal.service.CarService;
import com.autoxpress.usedcarportal.service.AppointmentService;
import com.autoxpress.usedcarportal.model.Car;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public String showAdminDashboard(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        
        // Sort cars by createdAt in descending order (newest first)
        List<Car> cars = carService.getAllCars();
        cars.sort(Comparator.comparing(Car::getCreatedAt).reversed());
        model.addAttribute("cars", cars);
        
        model.addAttribute("appointments", appointmentService.findAll());
        return "admin-users";
    }

    @PostMapping("/user/set-admin/{id}")
    public String setAdmin(@PathVariable Long id) {
        userService.setAdminRole(id);
        return "redirect:/admin?success=admin-set";
    }

    @PostMapping("/car/activate/{id}")
    public String activateCar(@PathVariable Long id) {
        carService.activateCar(id);
        return "redirect:/admin?success=car-activated";
    }

    @PostMapping("/car/deactivate/{id}")
    public String deactivateCar(@PathVariable Long id) {
        carService.deactivateCar(id);
        return "redirect:/admin?success=car-deactivated";
    }

    @PostMapping("/appointment/approve/{id}")
    public String approveAppointment(@PathVariable Long id) {
        appointmentService.approveAppointment(id);
        return "redirect:/admin?success=appointment-approved";
    }

    @PostMapping("/appointment/deny/{id}")
    public String denyAppointment(@PathVariable Long id) {
        appointmentService.denyAppointment(id);
        return "redirect:/admin?success=appointment-denied";
    }
}