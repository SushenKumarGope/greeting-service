package com.demo.greetingservice.services;

import com.demo.greetingservice.clients.MessageServiceClient;
import com.demo.greetingservice.clients.NameServiceClient;
import com.demo.greetingservice.requests.Name;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GreetingService {

    private final NameServiceClient nameServiceClient;
    private final MessageServiceClient messageServiceClient;

    public GreetingService(NameServiceClient nameServiceClient, MessageServiceClient messageServiceClient){
        this.messageServiceClient=messageServiceClient;
        this.nameServiceClient = nameServiceClient;
    }

    public String greet(Name name){
        String traceId = UUID.randomUUID().toString();
        //call the dependent services here;
        return messageServiceClient.getMessage(traceId)+" "+ nameServiceClient.getCompleteName(name,traceId);
    }
}
