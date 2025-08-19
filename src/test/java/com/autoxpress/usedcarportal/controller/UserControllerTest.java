package com.autoxpress.usedcarportal.controller;

import com.autoxpress.usedcarportal.model.*;
import com.autoxpress.usedcarportal.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private CarService carService;

    @Mock
    private AppointmentService appointmentService;

    @Mock
    private BidService bidService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private User testUser;
    private Car testCar;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        
        testCar = new Car();
        testCar.setId(1L);
        testCar.setUser(testUser);
        testCar.setActive(true);
    }

    @Test
    void testShowProfile() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarsByUserId(1L)).thenReturn(Arrays.asList(testCar));
        when(appointmentService.findAll()).thenReturn(Arrays.asList());
        when(bidService.getBidsByCarOwner(1L)).thenReturn(Arrays.asList());
        when(bidService.getBidsBybidder(1L)).thenReturn(Arrays.asList());

        mockMvc.perform(get("/user/profile").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("user-profile"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("cars"))
                .andExpect(model().attributeExists("appointments"))
                .andExpect(model().attributeExists("bids"))
                .andExpect(model().attributeExists("myAppointments"))
                .andExpect(model().attributeExists("myBids"));
    }

    @Test
    void testUpdateProfile() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        mockMvc.perform(post("/user/profile/update").principal(authentication)
                .param("email", "newemail@example.com")
                .param("phone", "123-456-7890"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(userService).updateUser(any(User.class));
    }

    @Test
    void testDeleteCar() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarById(1L)).thenReturn(testCar);

        mockMvc.perform(post("/user/car/1/delete").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(carService).deleteCar(1L);
    }

    @Test
    void testDeleteCarNotOwner() throws Exception {
        User otherUser = new User();
        otherUser.setId(2L);
        testCar.setUser(otherUser);

        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarById(1L)).thenReturn(testCar);

        mockMvc.perform(post("/user/car/1/delete").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));
    }

    @Test
    void testBookAppointment() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarById(1L)).thenReturn(testCar);

        mockMvc.perform(post("/user/appointment/book/1").principal(authentication)
                .param("date", "2025-07-01")
                .param("time", "10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(appointmentService).bookAppointment(any(Appointment.class));
    }

    @Test
    void testPlaceBid() throws Exception {
        User otherUser = new User();
        otherUser.setId(2L);
        testCar.setUser(otherUser);

        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarById(1L)).thenReturn(testCar);

        mockMvc.perform(post("/user/bid/place/1").principal(authentication)
                .param("amount", "25000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(bidService).placeBid(any(Bid.class));
    }

    @Test
    void testPlaceBidOnOwnCar() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(carService.getCarById(1L)).thenReturn(testCar);

        mockMvc.perform(post("/user/bid/place/1").principal(authentication)
                .param("amount", "25000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));
    }

    @Test
    void testConfirmAppointment() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        mockMvc.perform(post("/user/appointment/1/confirm").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(appointmentService).approveAppointment(1L);
    }

    @Test
    void testCancelAppointment() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        mockMvc.perform(post("/user/appointment/1/cancel").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(appointmentService).denyAppointment(1L);
    }

    @Test
    void testAcceptBid() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        mockMvc.perform(post("/user/bid/1/accept").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(bidService).acceptBid(1L, 1L);
    }

    @Test
    void testRejectBid() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        mockMvc.perform(post("/user/bid/1/reject").principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/profile"));

        verify(bidService).rejectBid(1L, 1L);
    }
}