package com.demo.greetingservice.clients;

import com.demo.greetingservice.requests.Name;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;

class MessageServiceClientTest {
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private MessageServiceClient messageServiceClient;

    private final String baseUrl = "http://localhost:8081";
    private final String endpoint = "/message";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    messageServiceClient = new MessageServiceClient(baseUrl, endpoint, restTemplate);
    }

    @Test
    void getMessageWithSuccess() {
        String traceId = "trace-123";
        String expectedResponse = "Hello";


        ResponseEntity<String> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq(baseUrl + endpoint),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(responseEntity);

        String result = messageServiceClient.getMessage(traceId);

        assertEquals(expectedResponse, result);
        verify(restTemplate, times(1)).exchange(eq(baseUrl + endpoint), eq(HttpMethod.GET), any(HttpEntity.class),
                eq(String.class));
    }

    @Test
    void getMessageWithStatusCodeException() {
        String traceId = "trace-123";

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(mock(HttpStatusCodeException.class));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                messageServiceClient.getMessage(traceId));

        assertTrue(exception.getMessage().contains("Downstream service error"));
    }

    @Test
    void getMessageWithRestClientException() {
        String traceId = "trace-123";

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RestClientException("Service unavailable"));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                messageServiceClient.getMessage(traceId));

        assertTrue(exception.getMessage().contains("Downstream service unavailable"));
    }
}
