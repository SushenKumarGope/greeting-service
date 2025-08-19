package com.demo.greetingservice.controllers;

import com.demo.greetingservice.requests.Name;
import com.demo.greetingservice.services.GreetingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GreetingController.class)
class GreetingControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GreetingService greetingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/v1/greeting/healthCheck"))
                .andExpect(status().isOk())
                .andExpect(content().string("Up"));
    }

    @Test
    void testGreet() throws Exception {
        Name name = new Name("John", "Cena");
        when(greetingService.greet(any(Name.class))).thenReturn("Hello John Cena");

        mockMvc.perform(post("/v1/greeting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(name)))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello John Cena"));
    }

    @Test
    void testGreetWithInvalidRequest() throws Exception {
        String invalidJson = "{\"name\":\"John\"}";

        mockMvc.perform(post("/v1/greeting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
