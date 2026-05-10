package com.examly.springapp.exception;

public class InvalidPollRequestException extends RuntimeException{
    public InvalidPollRequestException(String message)
    {
        super(message);
    }
}
