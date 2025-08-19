package com.demo.greetingservice.clients;

import com.demo.greetingservice.requests.Name;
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
public class NameServiceClient {
    public static final Logger LOGGER = LoggerFactory.getLogger(NameServiceClient.class);
    private final String baseUrl;
    private final String endpoint;
    private final RestTemplate restTemplate;

    public NameServiceClient(
            @Value("${nameService.base.url}") String baseUrl,
            @Value("${nameService.message.api.endpoint}") String endpoint,
            RestTemplate restTemplate) {
        this.baseUrl = baseUrl;
        this.endpoint = endpoint;
        this.restTemplate = restTemplate;
    }

    public String getCompleteName(Name name,String traceId){
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-trace-id",traceId);
        String  url=baseUrl+endpoint;
        LOGGER.info("{} is called with traceId: {}",url,traceId);

        HttpEntity<Name> httpEntity = new HttpEntity<>(name,headers);

        try{
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,httpEntity,
                    String.class);
            return  response.getBody();
        }catch (HttpStatusCodeException e) {
            LOGGER.error("{} returned error: {} with traceId: {}",url, e.getStatusCode(), traceId, e);
            throw new RuntimeException("Downstream service error", e);
        } catch (RestClientException e) {
            LOGGER.error("Failed to call {} with traceId: {}",url, traceId, e);
            throw new RuntimeException("Downstream service unavailable", e);
        }
    }
}
