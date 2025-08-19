package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.service.CarService;
import com.autoxpress.usedcarportal.service.UserService;
import com.autoxpress.usedcarportal.service.FileUploadService;
import com.autoxpress.usedcarportal.service.AppointmentService;
import com.autoxpress.usedcarportal.service.BidService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CarControllerTest {

    @Mock
    private CarService carService;

    @Mock
    private UserService userService;

    @Mock
    private AppointmentService appointmentService;

    @Mock
    private BidService bidService;

    @Mock
    private FileUploadService fileUploadService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CarController carController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(carController).build();
    }

    @Test
    void testShowCarList() throws Exception {
        List<Car> cars = Arrays.asList(new Car(), new Car());
        when(carService.getActiveCars()).thenReturn(cars);

        mockMvc.perform(get("/cars"))
                .andExpect(status().isOk())
                .andExpect(view().name("car-list"))
                .andExpect(model().attributeExists("cars"));
    }

    @Test
    void testFilterCars() throws Exception {
        List<Car> cars = Arrays.asList(new Car(), new Car());
        when(carService.searchCars(anyString(), anyString(), any(), any(), any())).thenReturn(cars);

        mockMvc.perform(get("/cars/filter")
                .param("make", "Toyota")
                .param("carModel", "Camry"))
                .andExpect(status().isOk())
                .andExpect(view().name("car-list"))
                .andExpect(model().attributeExists("cars"));
    }

    @Test
    void testShowCarDetails() throws Exception {
        Car car = new Car();
        car.setActive(true);
        User owner = new User();
        owner.setId(1L);
        car.setUser(owner);

        User currentUser = new User();
        currentUser.setId(1L);

        when(carService.getCarById(1L)).thenReturn(car);
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(currentUser);

        mockMvc.perform(get("/cars/1").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("car-details"))
                .andExpect(model().attributeExists("car"))
                .andExpect(model().attributeExists("isOwner"));
    }

    @Test
    void testShowCarDetailsNotFound() throws Exception {
        when(carService.getCarById(1L)).thenReturn(null);

        mockMvc.perform(get("/cars/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cars?error=notfound"));
    }

    @Test
    void testShowPostForm() throws Exception {
        mockMvc.perform(get("/cars/post"))
                .andExpect(status().isOk())
                .andExpect(view().name("car-post"))
                .andExpect(model().attributeExists("car"));
    }

    @Test
    void testPostCarWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/cars/post"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testPostCarWithAuthentication() throws Exception {
        User user = new User();
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(user);

        MockMultipartFile file = new MockMultipartFile("imageFile", "test.jpg", "image/jpeg", "test data".getBytes());

        mockMvc.perform(multipart("/cars/post")
                .file(file)
                .param("make", "Toyota")
                .param("model", "Camry")
                .param("registrationYear", "2020")
                .param("price", "25000")
                .principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cars?success=posted"));

        verify(carService).saveCar(any(Car.class));
    }

    @Test
    void testShowEditForm() throws Exception {
        Car car = new Car();
        car.setActive(true);
        User owner = new User();
        owner.setId(1L);
        car.setUser(owner);

        User currentUser = new User();
        currentUser.setId(1L);

        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(currentUser);
        when(carService.getCarById(1L)).thenReturn(car);

        mockMvc.perform(get("/cars/1/edit").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("car-edit"))
                .andExpect(model().attributeExists("car"));
    }

    @Test
    void testDeactivateCar() throws Exception {
        Car car = new Car();
        car.setActive(true);
        User owner = new User();
        owner.setId(1L);
        car.setUser(owner);

        User currentUser = new User();
        currentUser.setId(1L);

        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(currentUser);
        when(carService.getCarById(1L)).thenReturn(car);

        mockMvc.perform(post("/cars/1/deactivate").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile?success=deactivated"));

        verify(carService).deactivateCar(1L);
    }

    @Test
    void testActivateCar() throws Exception {
        Car car = new Car();
        car.setActive(false);
        User owner = new User();
        owner.setId(1L);
        car.setUser(owner);

        User currentUser = new User();
        currentUser.setId(1L);

        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(currentUser);
        when(carService.getCarById(1L)).thenReturn(car);

        mockMvc.perform(post("/cars/1/activate").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile?success=activated"));

        verify(carService).activateCar(1L);
    }
}