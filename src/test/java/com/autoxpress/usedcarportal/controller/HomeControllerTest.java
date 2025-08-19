package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.service.CarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarService carService;

    private List<Car> mockCars;

    @BeforeEach
    void setUp() {
        // Create mock cars for testing
        Car car1 = new Car();
        car1.setId(1L);
        car1.setMake("Toyota");
        car1.setModel("Camry");
        car1.setRegistrationYear(2020); // Fixed: changed from setYear to setRegistrationYear
        car1.setPrice(25000.0);

        Car car2 = new Car();
        car2.setId(2L);
        car2.setMake("Honda");
        car2.setModel("Civic");
        car2.setRegistrationYear(2019); // Fixed: changed from setYear to setRegistrationYear
        car2.setPrice(22000.0);

        mockCars = Arrays.asList(car1, car2);
    }


    @Test
    void testHomePageWithNoCars() throws Exception {
        // Mock the service to return empty list
        when(carService.getActiveCars()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("cars"));
    }



    @Test
    void testAboutPage() throws Exception {
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(view().name("about"));
    }

    @Test
    void testContactPage() throws Exception {
        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk())
                .andExpect(view().name("contact"));
    }

    @Test
    void testPostCarPage() throws Exception {
        mockMvc.perform(get("/post"))
                .andExpect(status().isOk())
                .andExpect(view().name("car-post"))
                .andExpect(model().attributeExists("car"));
    }

    @Test
    void testCarListRedirect() throws Exception {
        mockMvc.perform(get("/car-list"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cars"));
    }


}