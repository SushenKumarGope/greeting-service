package com.demo.greetingservice.clients;

import com.demo.greetingservice.exceptions.DownstreamServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class MessageServiceClient {
  public static final Logger LOGGER = LoggerFactory.getLogger(MessageServiceClient.class);

  private final String baseUrl;
  private final String endpoint;
  private final RestTemplate restTemplate;

  public MessageServiceClient(
      @Value("${messageService.base.url}") String baseUrl,
      @Value("${messageService.message.api.endpoint}") String endpoint,
      RestTemplate restTemplate) {
    this.baseUrl = baseUrl;
    this.endpoint = endpoint;
    this.restTemplate = restTemplate;
  }

  public String getMessage(String traceId) {
    HttpHeaders headers = new HttpHeaders();
    headers.add("X-trace-id", traceId);
    String url = baseUrl + endpoint;
    LOGGER.info("{} is called with traceId: {}", url, traceId);

    HttpEntity<Void> httpEntity = new HttpEntity<>(headers);

    try {
      ResponseEntity<String> response =
          restTemplate.exchange(url, HttpMethod.GET, httpEntity, String.class);
      return response.getBody();
    } catch (HttpStatusCodeException e) {
      LOGGER.error("{} returned error: {} with traceId: {}", url, e.getStatusCode(), traceId, e);
      throw new DownstreamServiceException("Downstream service error", e);
    } catch (RestClientException e) {
      LOGGER.error("Failed to call {} with traceId: {}", url, traceId, e);
      throw new DownstreamServiceException("Downstream service unavailable", e);
    }
  }
}
