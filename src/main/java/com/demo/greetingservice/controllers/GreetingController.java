package com.demo.greetingservice.controllers;

import com.demo.greetingservice.requests.Name;
import com.demo.greetingservice.services.GreetingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.apache.catalina.connector.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/greeting")
public class GreetingController {
    public static final Logger LOGGER = LoggerFactory.getLogger(GreetingController.class);

    private GreetingService greetingService;

    public GreetingController(GreetingService greetingService){
        this.greetingService=greetingService;
    }
    @GetMapping("/healthCheck")
    @Operation(
            summary = "Health Check",
            description = "return Up if service is up"
    )
    public ResponseEntity<String> getServiceStatus(){
        return ResponseEntity.ok("Up");
    }

    @PostMapping
    @Operation(
            summary = "Greet a user",
            description = "Concatenates first name and last name and returns a greeting message"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully greeted user"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<String> greet( @Valid @RequestBody Name name){
        LOGGER.info("RequestBody: {}",name);
        String response = greetingService.greet(name);
        return ResponseEntity.ok(response);
    }
}
