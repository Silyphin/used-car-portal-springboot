package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private CarService carService;

    // Root and home mappings - show featured cars on homepage
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        // Get only the first 6 cars for featured section on homepage
        List<Car> allCars = carService.getActiveCars();
        List<Car> featuredCars = allCars.size() > 6 ? allCars.subList(0, 6) : allCars;
        model.addAttribute("cars", featuredCars);
        return "index"; // matches index.html
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    // Add mapping for /post to redirect to car posting form
    @GetMapping("/post")
    public String postCar(Model model) {
        model.addAttribute("car", new Car());
        return "car-post";
    }

    // Optional: Keep a simple redirect to main car listing
    @GetMapping("/car-list")
    public String carListRedirect() {
        return "redirect:/cars";
    }
    
}