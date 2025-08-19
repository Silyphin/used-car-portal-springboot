package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.service.CarService;
import com.autoxpress.usedcarportal.service.UserService;
import com.autoxpress.usedcarportal.service.FileUploadService;

import java.util.List;
import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.autoxpress.usedcarportal.model.Appointment;
import com.autoxpress.usedcarportal.model.Bid;
import com.autoxpress.usedcarportal.service.AppointmentService;
import com.autoxpress.usedcarportal.service.BidService;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/cars")
public class CarController {
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private BidService bidService;
    
    @Autowired
    private FileUploadService fileUploadService;

    @GetMapping
    public String showCarList(Model model) {
        List<Car> cars = carService.getActiveCars();
        model.addAttribute("cars", cars);
        return "car-list";
    }

    @GetMapping("/filter") 
    public String filterCars(@RequestParam(required = false) String make,
                            @RequestParam(required = false) String carModel,
                            @RequestParam(required = false) Integer year,
                            @RequestParam(required = false) Double minPrice,
                            @RequestParam(required = false) Double maxPrice,
                            Model model) {
        List<Car> cars = carService.searchCars(make, carModel, year, minPrice, maxPrice);
        model.addAttribute("cars", cars);
        return "car-list";
    }

    @GetMapping("/{id}")
    public String showCarDetails(@PathVariable Long id, Model model, Authentication authentication) {
        Car car = carService.getCarById(id);
        if (car == null || !car.isActive()) {
            return "redirect:/cars?error=notfound";
        }
        model.addAttribute("car", car);
        
        // Check if current user owns this car
        if (authentication != null) {
            User currentUser = userService.findByUsername(authentication.getName());
            model.addAttribute("isOwner", car.getUser().getId().equals(currentUser.getId()));
        }
        
        return "car-details";
    }

    @GetMapping("/post")
    public String showPostForm(Model model) {
        model.addAttribute("car", new Car());
        return "car-post";
    }

    @PostMapping("/post")
    public String postCar(@ModelAttribute Car car, 
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userService.findByUsername(authentication.getName());
            car.setUser(user);
            car.setActive(true);
            car.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            car.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = fileUploadService.saveImage(imageFile);
                car.setImagePath(imagePath);
            }
            
            carService.saveCar(car);
            redirectAttributes.addFlashAttribute("success", "Car posted successfully!");
            return "redirect:/cars?success=posted";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error posting car: " + e.getMessage());
            return "redirect:/cars/post";
        }
    }

    // Show edit form - separate page
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car == null || !car.isActive()) {
            return "redirect:/cars?error=notfound";
        }
        
        if (!car.getUser().getId().equals(user.getId())) {
            return "redirect:/cars?error=unauthorized";
        }
        
        model.addAttribute("car", car);
        return "car-edit";
    }

    // Process edit form - FIXED: Single method to handle edit with file upload
    @PostMapping("/{id}/edit")
    public String editCar(@PathVariable Long id, 
                         @ModelAttribute Car car,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         Authentication authentication, 
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car existingCar = carService.getCarById(id);
        
        if (existingCar == null || !existingCar.isActive()) {
            redirectAttributes.addFlashAttribute("error", "Car not found");
            return "redirect:/cars?error=notfound";
        }
        
        if (!existingCar.getUser().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized access");
            return "redirect:/cars?error=unauthorized";
        }
        
        // Validation
        if (car.getMake() == null || car.getMake().trim().isEmpty()) {
            model.addAttribute("car", existingCar);
            model.addAttribute("error", "Make is required");
            return "car-edit";
        }
        if (car.getModel() == null || car.getModel().trim().isEmpty()) {
            model.addAttribute("car", existingCar);
            model.addAttribute("error", "Model is required");
            return "car-edit";
        }
        if (car.getRegistrationYear() == null || car.getRegistrationYear() <= 0) {
            model.addAttribute("car", existingCar);
            model.addAttribute("error", "Valid year is required");
            return "car-edit";
        }
        if (car.getPrice() == null || car.getPrice() <= 0) {
            model.addAttribute("car", existingCar);
            model.addAttribute("error", "Valid price is required");
            return "car-edit";
        }
        
        try {
            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                // Delete old image if it exists
                if (existingCar.getImagePath() != null && existingCar.getImagePath().startsWith("/uploads/")) {
                    fileUploadService.deleteImage(existingCar.getImagePath());
                }
                // Save new image
                String imagePath = fileUploadService.saveImage(imageFile);
                existingCar.setImagePath(imagePath);
            } else if (car.getImagePath() != null && !car.getImagePath().trim().isEmpty()) {
                // Use URL if provided and no file uploaded
                existingCar.setImagePath(car.getImagePath());
            }
            // If neither file nor URL provided, keep existing image
            
            // Update fields
            existingCar.setMake(car.getMake());
            existingCar.setModel(car.getModel());
            existingCar.setRegistrationYear(car.getRegistrationYear());
            existingCar.setPrice(car.getPrice());
            existingCar.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            carService.saveCar(existingCar);
            redirectAttributes.addFlashAttribute("success", "Car updated successfully!");
            return "redirect:/cars/" + id + "?success=updated";
            
        } catch (Exception e) {
            model.addAttribute("car", existingCar);
            model.addAttribute("error", "Error updating car: " + e.getMessage());
            return "car-edit";
        }
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateCar(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car != null && car.isActive() && car.getUser().getId().equals(user.getId())) {
            carService.deactivateCar(id);
            return "redirect:/user/profile?success=deactivated";
        }
        
        return "redirect:/user/profile?error=unauthorized";
    }

    @PostMapping("/{id}/delete")
    public String deleteCar(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car != null && car.getUser().getId().equals(user.getId())) {
            // Delete image file if it exists
            if (car.getImagePath() != null && car.getImagePath().startsWith("/uploads/")) {
                fileUploadService.deleteImage(car.getImagePath());
            }
            carService.deleteCar(id);
            return "redirect:/user/profile?success=deleted";
        }
        
        return "redirect:/cars?error=unauthorized";
    }
    
    @PostMapping("/{id}/bid/place")
    public String placeBid(@PathVariable Long id, 
                          @RequestParam double amount, 
                          Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car == null || !car.isActive()) {
            return "redirect:/cars/" + id + "?error=car-not-found";
        }
        
        // Check if user is trying to bid on their own car
        if (car.getUser().getId().equals(user.getId())) {
            return "redirect:/cars/" + id + "?error=cannot-bid-own-car";
        }
        
        try {
            Bid bid = new Bid();
            bid.setCar(car);
            bid.setBidder(user);
            bid.setAmount(amount);
            bid.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            bid.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            bidService.placeBid(bid);
            return "redirect:/cars/" + id + "?success=bid-placed";
        } catch (IllegalArgumentException e) {
            return "redirect:/cars/" + id + "?error=bid-failed";
        }
    }

    @PostMapping("/{id}/appointment/book")
    public String bookAppointment(@PathVariable Long id, 
                                @RequestParam LocalDate date, 
                                @RequestParam LocalTime time, 
                                Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car == null || !car.isActive()) {
            return "redirect:/cars/" + id + "?error=car-not-found";
        }
        
        // Check if user is trying to book appointment for their own car
        if (car.getUser().getId().equals(user.getId())) {
            return "redirect:/cars/" + id + "?error=cannot-book-own-car";
        }
        
        try {
            Appointment appointment = new Appointment();
            appointment.setCar(car);
            appointment.setUser(user);
            appointment.setAppointmentDate(date);
            appointment.setAppointmentTime(time);
            appointment.setStatus("PENDING");
            appointment.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            appointment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            
            appointmentService.bookAppointment(appointment);
            return "redirect:/cars/" + id + "?success=appointment-booked";
        } catch (Exception e) {
            return "redirect:/cars/" + id + "?error=appointment-failed";
        }
    }
    @PostMapping("/{id}/activate")
    public String activateCar(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        Car car = carService.getCarById(id);
        
        if (car != null && !car.isActive() && car.getUser().getId().equals(user.getId())) {
            carService.activateCar(id);
            return "redirect:/user/profile?success=activated";
        }
        
        return "redirect:/user/profile?error=unauthorized";
    }
}