package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.Car;
import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.model.Appointment;
import com.autoxpress.usedcarportal.service.UserService;
import com.autoxpress.usedcarportal.service.CarService;
import com.autoxpress.usedcarportal.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private CarService carService;

    @Mock
    private AppointmentService appointmentService;

    @InjectMocks
    private AdminController adminController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminController).build();
    }

    @Test
    void testShowAdminDashboard() throws Exception {
        List<User> users = Arrays.asList(new User(), new User());
        List<Car> cars = Arrays.asList(new Car(), new Car());
        List<Appointment> appointments = Arrays.asList(new Appointment(), new Appointment());

        when(userService.getAllUsers()).thenReturn(users);
        when(carService.getAllCars()).thenReturn(cars);
        when(appointmentService.findAll()).thenReturn(appointments);

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-users"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attributeExists("cars"))
                .andExpect(model().attributeExists("appointments"));
    }

    @Test
    void testSetAdmin() throws Exception {
        mockMvc.perform(post("/admin/user/set-admin/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success=admin-set"));

        verify(userService).setAdminRole(1L);
    }

    @Test
    void testActivateCar() throws Exception {
        mockMvc.perform(post("/admin/car/activate/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success=car-activated"));

        verify(carService).activateCar(1L);
    }

    @Test
    void testDeactivateCar() throws Exception {
        mockMvc.perform(post("/admin/car/deactivate/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success=car-deactivated"));

        verify(carService).deactivateCar(1L);
    }

    @Test
    void testApproveAppointment() throws Exception {
        mockMvc.perform(post("/admin/appointment/approve/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success=appointment-approved"));

        verify(appointmentService).approveAppointment(1L);
    }

    @Test
    void testDenyAppointment() throws Exception {
        mockMvc.perform(post("/admin/appointment/deny/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success=appointment-denied"));

        verify(appointmentService).denyAppointment(1L);
    }
}