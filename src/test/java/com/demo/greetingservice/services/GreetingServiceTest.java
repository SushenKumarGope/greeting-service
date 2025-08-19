package com.demo.greetingservice.services;

import com.demo.greetingservice.clients.MessageServiceClient;
import com.demo.greetingservice.clients.NameServiceClient;
import com.demo.greetingservice.requests.Name;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class GreetingServiceTest {
    @Mock
    private NameServiceClient nameServiceClient;

    @Mock
    private MessageServiceClient messageServiceClient;

    @InjectMocks
    private GreetingService greetingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGreet() {
        Name name = new Name("John", "Cena");

        when(messageServiceClient.getMessage(anyString())).thenReturn("Hello");
        when(nameServiceClient.getCompleteName(any(Name.class), anyString())).thenReturn("John Cena");

        String result = greetingService.greet(name);

        assertEquals("Hello John Cena", result);
    }
}
