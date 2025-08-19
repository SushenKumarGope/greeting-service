package com.demo.greetingservice.clients;

import com.demo.greetingservice.requests.Name;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NameServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private NameServiceClient nameServiceClient;

    private final String baseUrl = "http://localhost:8080";
    private final String endpoint = "/name";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        nameServiceClient = new NameServiceClient(baseUrl, endpoint, restTemplate);
    }

    @Test
    void testGetCompleteNameWithSuccess() {
        Name name = new Name("John", "Cena");
        String traceId = "trace-123";
        String expectedResponse = "John Cena";


        ResponseEntity<String> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq(baseUrl + endpoint),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(responseEntity);

        String result = nameServiceClient.getCompleteName(name, traceId);

        assertEquals(expectedResponse, result);
        verify(restTemplate, times(1)).exchange(eq(baseUrl + endpoint), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class));
    }

    @Test
    void testGetCompleteNameWithStatusCodeException() {
        Name name = new Name("John", "Cena");
        String traceId = "trace-123";

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(mock(HttpStatusCodeException.class));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                nameServiceClient.getCompleteName(name, traceId));

        assertTrue(exception.getMessage().contains("Downstream service error"));
    }

    @Test
    void testGetCompleteNameWithRestClientException() {
        Name name = new Name("John", "Cena");
        String traceId = "trace-123";

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RestClientException("Service unavailable"));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                nameServiceClient.getCompleteName(name, traceId));

        assertTrue(exception.getMessage().contains("Downstream service unavailable"));
    }
}
