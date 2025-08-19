package com.demo.greetingservice.exceptions;

public class DownstreamServiceException extends RuntimeException {
    public DownstreamServiceException(String message, Throwable cause){
        super(message,cause);
    }

}
