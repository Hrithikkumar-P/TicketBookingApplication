package com.hk.ticketbooking.app.exceptions;

public class InvalidDateRangeException extends RuntimeException{
    public InvalidDateRangeException(String message){
        super(message);
    }
}
